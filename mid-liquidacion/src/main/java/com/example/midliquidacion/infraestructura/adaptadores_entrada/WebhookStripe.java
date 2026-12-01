package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/webhook-stripe")
public class WebhookStripe {

    private final CrearMovimientoIn crearMovimientoIn;
    private final String webhookSecret;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public WebhookStripe(CrearMovimientoIn crearMovimientoIn,
                        // Se inicializa con el secreto del webhook configurado en .properties; este secreto valida que Stripe firmó el evento.
                        @Value("${stripe.webhook.secret:${STRIPE_WEBHOOK_SECRET:}}") String webhookSecret) {
        this.crearMovimientoIn = crearMovimientoIn;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping
    public ResponseEntity<MoviemientoSalidaDTO> recibirWebhook(@RequestHeader(value = "Stripe-Signature", required = false) String stripeSignature,
                                                               @RequestBody String payload) {
        // Stripe envía aquí el payload JSON crudo y el encabezado que contiene la firma del evento.
        if (webhookSecret == null || webhookSecret.isBlank()) {
            throw new IllegalStateException("Falta la variable stripe.webhook.secret / STRIPE_WEBHOOK_SECRET");
        }
        if (stripeSignature == null || stripeSignature.isBlank()) {
            // Sin la firma, no podemos comprobar que el webhook realmente provenga de Stripe.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        JsonNode payloadJson;
        try {
            payloadJson = objectMapper.readTree(payload);
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Event event;
        try {
            event = Webhook.constructEvent(payload, stripeSignature, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        if (!"checkout.session.completed".equals(event.getType())) {
            return ResponseEntity.ok().build();
        }

        JsonNode objetoPago = payloadJson.path("data").path("object");
        JsonNode metadata = objetoPago.path("metadata");
        if (metadata.isMissingNode() || metadata.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        String referencia = objetoPago.path("id").asText("").trim();
        String cedula = metadata.path("cedula").asText("").trim();
        String montoTexto = metadata.path("monto").asText("").trim();
        if (referencia.isBlank() || cedula.isBlank() || montoTexto.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        return ResponseEntity.ok(
                crearMovimientoIn.crearMovimiento(cedula, "recarga", referencia, monto)
        );
    }
}
