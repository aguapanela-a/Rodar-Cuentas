package com.example.midliquidacion.infraestructura.adaptadores_salida;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ConsultaCRUDCuentasOutImplTest {

    private static final String BASE_URL = "http://cuentas.test";

    private MockRestServiceServer servidor;
    private ConsultaCRUDCuentasOutImpl adaptador;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        servidor = MockRestServiceServer.bindTo(builder).build();
        adaptador = new ConsultaCRUDCuentasOutImpl(builder.build());
    }

    @Test
    void consultaLiquidacionesDelUsuario() {
        servidor.expect(requestTo(BASE_URL + "/usuarios/123/liquidaciones"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id":"liq-1","referencia":"viaje-1","cedula":"123","estado":"pendiente"}]
                        """, MediaType.APPLICATION_JSON));

        var liquidaciones = adaptador.consultarViaje("123");

        assertEquals(1, liquidaciones.size());
        assertEquals("liq-1", liquidaciones.getFirst().getId());
        assertEquals("viaje-1", liquidaciones.getFirst().getReferencia());
        servidor.verify();
    }

    @Test
    void consultaMovimientosConFiltrosDeDebitoYPaginacion() {
        servidor.expect(requestTo(BASE_URL + "/usuarios/123/movimientos?tipo=debito&pagina=1&tamano=100"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("tipo", "debito"))
                .andExpect(queryParam("pagina", "1"))
                .andExpect(queryParam("tamano", "100"))
                .andRespond(withSuccess("""
                        {"cedula":"123","pagina":1,"tamano":100,"total":1,
                         "datos":[{"monto":2450,"tipo":"debito","referencia":"viaje-1",
                                   "creadoEn":"2026-02-01T10:00:00Z"}]}
                        """, MediaType.APPLICATION_JSON));

        var historial = adaptador.consultarMovimientos("123");

        assertEquals(1, historial.getDatos().size());
        assertEquals(2450L, historial.getDatos().getFirst().getMonto());
        assertEquals("viaje-1", historial.getDatos().getFirst().getReferencia());
        servidor.verify();
    }

    @Test
    void consultaSaldoYUsuarioUsandoElContratoDeCuentas() {
        servidor.expect(requestTo(BASE_URL + "/usuarios/123/billetera"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"cedula\":\"123\",\"saldo\":5000,\"moneda\":\"COP\"}",
                        MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(BASE_URL + "/usuarios/123"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"cedula\":\"123\",\"nombreCompleto\":\"Ana Torres\","
                                + "\"correo\":\"ana@example.com\",\"estado\":\"activo\"}",
                        MediaType.APPLICATION_JSON));

        var billetera = adaptador.consultarSaldo("123");
        var usuario = adaptador.obtenerUsuario("123");

        assertEquals(0, billetera.getSaldo().compareTo(new java.math.BigDecimal("5000")));
        assertEquals("Ana Torres", usuario.orElseThrow().getPrimer_nombre());
        servidor.verify();
    }

    @Test
    void actualizaEstadoYConvierteErroresDeCliente() {
        servidor.expect(requestTo(BASE_URL + "/liquidaciones/liq-1"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"estado\":\"realizada\"}"))
                .andRespond(withNoContent());
        servidor.expect(requestTo(BASE_URL + "/usuarios/123/billetera"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        adaptador.actualizarEstadoLiquidacion("liq-1", "realizada");
        var error = assertThrows(
                com.example.midliquidacion.dominio.excepciones.LiquidationException.class,
                () -> adaptador.consultarSaldo("123")
        );

        assertEquals("error_solicitud_servicio_externo", error.getCodigo());
        servidor.verify();
    }

    @Test
    void usuarioNoEncontradoSeRepresentaComoOptionalVacio() {
        servidor.expect(requestTo(BASE_URL + "/usuarios/123"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertEquals(java.util.Optional.empty(), adaptador.obtenerUsuario("123"));
        servidor.verify();
    }
}
