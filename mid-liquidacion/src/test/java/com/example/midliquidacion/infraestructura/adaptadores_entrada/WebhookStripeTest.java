package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;
import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class WebhookStripeTest {

    private static final String SECRET = "whsec_test_secret";
    private final CrearMovimientoIn movimientos = mock(CrearMovimientoIn.class);

    @Test
    void checkoutCompletadoRegistraRecargaConReferenciaDeStripe() throws Exception {
        String payload = evento("checkout.session.completed", "cs_test_123");
        MoviemientoSalidaDTO esperado = MoviemientoSalidaDTO.builder()
                .usuario_id("123456789")
                .tipo("recarga")
                .monto(new java.math.BigDecimal("1000"))
                .referencia("cs_test_123")
                .build();
        when(movimientos.crearMovimiento(
                "123456789", "recarga", "cs_test_123", new java.math.BigDecimal("1000")
        )).thenReturn(esperado);

        ResponseEntity<MoviemientoSalidaDTO> respuesta =
                controlador().recibirWebhook(firma(payload), payload);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(esperado, respuesta.getBody());
        verify(movimientos).crearMovimiento(
                "123456789", "recarga", "cs_test_123", new java.math.BigDecimal("1000")
        );
    }

    @Test
    void eventosDistintosDeCheckoutNoCreanMovimientos() throws Exception {
        String payload = evento("checkout.session.expired", "cs_test_123");

        ResponseEntity<MoviemientoSalidaDTO> respuesta =
                controlador().recibirWebhook(firma(payload), payload);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        verifyNoInteractions(movimientos);
    }

    @Test
    void firmaAusenteOInvalidaSeRechaza() throws Exception {
        String payload = evento("checkout.session.completed", "cs_test_123");
        WebhookStripe controlador = controlador();

        assertEquals(
                HttpStatus.BAD_REQUEST,
                controlador.recibirWebhook(null, payload).getStatusCode()
        );
        assertEquals(
                HttpStatus.BAD_REQUEST,
                controlador.recibirWebhook("t=1,v1=invalida", payload).getStatusCode()
        );
        verifyNoInteractions(movimientos);
    }

    @Test
    void checkoutSinReferenciaNoRegistraMovimiento() throws Exception {
        String payload = evento("checkout.session.completed", "");

        ResponseEntity<MoviemientoSalidaDTO> respuesta =
                controlador().recibirWebhook(firma(payload), payload);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        verifyNoInteractions(movimientos);
    }

    @Test
    void checkoutConMontoNoNumericoSeRechaza() throws Exception {
        String payload = evento("checkout.session.completed", "cs_test_123")
                .replace("\"monto\":\"1000\"", "\"monto\":\"no-es-monto\"");

        ResponseEntity<MoviemientoSalidaDTO> respuesta =
                controlador().recibirWebhook(firma(payload), payload);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        verifyNoInteractions(movimientos);
    }

    @Test
    void secretoAusenteFallaExplicitamente() {
        WebhookStripe controlador = new WebhookStripe(movimientos, " ");

        assertThrows(
                IllegalStateException.class,
                () -> controlador.recibirWebhook("signature", "{}")
        );
        verifyNoInteractions(movimientos);
    }

    private WebhookStripe controlador() {
        return new WebhookStripe(movimientos, SECRET);
    }

    private static String evento(String tipo, String sessionId) {
        return """
                {
                  "id":"evt_test_123",
                  "object":"event",
                  "api_version":"2025-03-31.basil",
                  "created":1764620000,
                  "data":{"object":{
                    "id":"%s",
                    "object":"checkout.session",
                    "metadata":{"cedula":"123456789","monto":"1000"}
                  }},
                  "livemode":false,
                  "pending_webhooks":1,
                  "type":"%s"
                }
                """.formatted(sessionId, tipo);
    }

    private static String firma(String payload) throws Exception {
        long timestamp = Instant.now().getEpochSecond();
        String signedContent = timestamp + "." + payload;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String digest = HexFormat.of().formatHex(mac.doFinal(signedContent.getBytes(StandardCharsets.UTF_8)));
        return "t=" + timestamp + ",v1=" + digest;
    }
}
