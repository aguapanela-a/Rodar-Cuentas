package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/webhook-stripe")
public class WebhookStripe {

    private static final Logger log = LoggerFactory.getLogger(WebhookStripe.class);

    private final CrearMovimientoIn crearMovimientoIn;
    private final String webhookSecret;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public WebhookStripe(CrearMovimientoIn crearMovimientoIn,
                         @Value("${stripe.webhook.secret:${STRIPE_WEBHOOK_SECRET:}}") String webhookSecret) {
        this.crearMovimientoIn = crearMovimientoIn;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping
    public ResponseEntity<MoviemientoSalidaDTO> recibirWebhook(
            @RequestHeader(value = "Stripe-Signature", required = false) String stripeSignature,
            @RequestBody String payload) {

        log.info("Webhook recibido. Firma presente: {}", stripeSignature != null && !stripeSignature.isBlank());

        if (webhookSecret == null || webhookSecret.isBlank()) {
            log.error("Falta stripe.webhook.secret / STRIPE_WEBHOOK_SECRET");
            throw new IllegalStateException("Falta la variable stripe.webhook.secret / STRIPE_WEBHOOK_SECRET");
        }
        if (stripeSignature == null || stripeSignature.isBlank()) {
            log.warn("Rechazado: falta el header Stripe-Signature");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        // Primero verificamos la firma, antes de confiar en el contenido
        Event event;
        try {
            event = Webhook.constructEvent(payload, stripeSignature, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.warn("Rechazado: firma inválida ({})", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        log.info("Firma OK. Evento {} de tipo {}", event.getId(), event.getType());

        if (!"checkout.session.completed".equals(event.getType())) {
            log.info("Evento ignorado: {}", event.getType());
            return ResponseEntity.ok().build();
        }

        JsonNode payloadJson;
        try {
            payloadJson = objectMapper.readTree(payload);
        } catch (JsonProcessingException e) {
            log.warn("Rechazado: el payload no es un JSON válido", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        JsonNode objetoPago = payloadJson.path("data").path("object");
        JsonNode metadata = objetoPago.path("metadata");
        log.info("Sesión {} metadata={}", objetoPago.path("id").asText(""), metadata);

        if (metadata.isMissingNode() || metadata.isEmpty()) {
            log.warn("Rechazado: la sesión {} no trae metadata", objetoPago.path("id").asText(""));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        String referencia = objetoPago.path("id").asText("").trim();
        String cedula = metadata.path("cedula").asText("").trim();
        String montoTexto = metadata.path("monto").asText("").trim();
        if (referencia.isBlank() || cedula.isBlank() || montoTexto.isBlank()) {
            log.warn("Rechazado: faltan datos. referencia='{}' cedula='{}' monto='{}'",
                    referencia, cedula, montoTexto);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto);
        } catch (NumberFormatException e) {
            log.warn("Rechazado: monto no numérico '{}'", montoTexto);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        log.info("Creando movimiento cedula={} monto={} ref={}", cedula, monto, referencia);
        try {
            MoviemientoSalidaDTO resultado =
                    crearMovimientoIn.crearMovimiento(cedula, "recarga", referencia, monto);
            log.info("Movimiento creado cedula={} ref={}", cedula, referencia);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            log.error("Falló crearMovimiento cedula={} ref={}", cedula, referencia, e);
            throw e;
        }
    }
}