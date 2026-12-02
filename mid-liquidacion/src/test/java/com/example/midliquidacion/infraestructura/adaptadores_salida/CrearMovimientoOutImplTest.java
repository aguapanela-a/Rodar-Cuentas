package com.example.midliquidacion.infraestructura.adaptadores_salida;

import com.example.midliquidacion.dominio.modelos.Movimiento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CrearMovimientoOutImplTest {

    private static final String BASE_URL = "http://cuentas.test";

    private MockRestServiceServer servidor;
    private CrearMovimientoOutImpl adaptador;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        servidor = MockRestServiceServer.bindTo(builder).build();
        adaptador = new CrearMovimientoOutImpl(builder.build());
    }

    @Test
    void enviaRecargaAlEndpointYFormatoDelApiDeCuentas() {
        servidor.expect(requestTo(BASE_URL + "/usuarios/123/movimientos"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(content().json("""
                        {"tipo":"recarga","monto":1500,"referencia":"cs_test_1"}
                        """))
                .andRespond(withSuccess());

        adaptador.crearMovimiento(new Movimiento(
                "123",
                "recarga",
                new BigDecimal("1500.00"),
                "cs_test_1",
                LocalDateTime.parse("2026-02-01T10:00:00")
        ));

        servidor.verify();
    }

    @Test
    void enviaDebitoConDescripcionAlMismoContrato() {
        servidor.expect(requestTo(BASE_URL + "/usuarios/123/movimientos"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {"tipo":"debito","monto":2450,"referencia":"v1",
                         "descripcion":"Liquidación del viaje v1"}
                        """))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CREATED));

        adaptador.registrarDebito("123", new BigDecimal("2450"), "v1", "Liquidación del viaje v1");

        servidor.verify();
    }

    @Test
    void importeNoEnteroNoSeEnvíaAlApi() {
        assertThrows(
                ArithmeticException.class,
                () -> adaptador.registrarDebito("123", new BigDecimal("1.5"), "v1", "desc")
        );
        servidor.verify();
    }
}
