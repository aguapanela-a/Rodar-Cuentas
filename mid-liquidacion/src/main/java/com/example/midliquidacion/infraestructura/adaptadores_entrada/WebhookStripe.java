package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;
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

        try {
            // constructEvent usa el webhook secret para validar la firma y convertir el JSON en un Event.
            Event event = Webhook.constructEvent(payload, stripeSignature, webhookSecret);

            // Solo el cierre exitoso de Checkout debe generar la recarga.
            if (!"checkout.session.completed".equals(event.getType())) {
                return ResponseEntity.ok().build();
            }

            // Leemos el objeto crudo del evento para obtener los datos personalizados enviados en la sesión.
            JsonNode payloadJson = objectMapper.readTree(payload);
            JsonNode metadata = payloadJson.path("data").path("object").path("metadata");

            if (metadata == null || metadata.isMissingNode() || metadata.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            // La cédula se mantiene como String porque así se identifica al usuario en la base de datos.
            String cedula = metadata.path("cedula").asText("").trim();
            if (cedula.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            // Stripe devuelve el monto como texto dentro de la metadata; lo convertimos a BigDecimal.
            BigDecimal monto = new BigDecimal(metadata.path("monto").asText("0"));

            // Creamos la recarga usando la cédula, el tipo fijo y una referencia vacía.
            return ResponseEntity.ok(
                    crearMovimientoIn.crearMovimiento(cedula, "recarga", "", monto)
            );
        } catch (SignatureVerificationException e) {
            // Si la firma no coincide, rechazamos el webhook sin procesarlo.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo procesar el webhook de Stripe", e);
        }
    }
}
