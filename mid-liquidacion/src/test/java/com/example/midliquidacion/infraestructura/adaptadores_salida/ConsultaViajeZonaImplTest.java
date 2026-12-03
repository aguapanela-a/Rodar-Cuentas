package com.example.midliquidacion.infraestructura.adaptadores_salida;

import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ConsultaViajeZonaImplTest {

    private static final String BASE_URL = "http://viajes.test";

    private MockRestServiceServer servidor;
    private ConsultaViajeZonaImpl adaptador;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        servidor = MockRestServiceServer.bindTo(builder).build();
        adaptador = new ConsultaViajeZonaImpl(builder.build());
    }

    @Test
    void consultaViajeZonaYPrimerViaje() {
        servidor.expect(requestTo(BASE_URL + "/viajes/v1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":"v1","usuarioId":"u1","zonaDestinoId":"z1","estado":"finalizado",
                         "inicioEn":"2026-02-01T10:00:00Z","finEn":"2026-02-01T10:10:00Z"}
                        """, MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(BASE_URL + "/zonas/z1"))
                .andRespond(withSuccess("{\"tipo\":\"recargo\"}", MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(BASE_URL + "/viajes?usuarioId=u1&estado=finalizado"))
                .andExpect(queryParam("usuarioId", "u1"))
                .andExpect(queryParam("estado", "finalizado"))
                .andRespond(withSuccess(
                        "{\"content\":[],\"totalElements\":1,\"totalPages\":1}",
                        MediaType.APPLICATION_JSON));

        var viaje = adaptador.consultarViaje("v1");
        var zona = adaptador.consultarZona("z1");
        boolean esPrimerViaje = adaptador.esPrimerViaje("u1");

        assertEquals("finalizado", viaje.estado());
        assertEquals("recargo", zona.tipo());
        assertTrue(esPrimerViaje);
        servidor.verify();
    }

    @Test
    void consultaTodasLasPaginasDelMes() {
        servidor.expect(requestTo(org.hamcrest.Matchers.containsString("/viajes?")))
                .andExpect(queryParam("usuarioId", "u1"))
                .andExpect(queryParam("page", "0"))
                .andExpect(queryParam("size", "100"))
                .andRespond(withSuccess("""
                        {"content":[{"id":"v1","usuarioId":"u1","zonaDestinoId":"z1","estado":"finalizado",
                                     "inicioEn":"2026-02-01T10:00:00Z","finEn":"2026-02-01T10:10:00Z"}],
                         "totalElements":2,"totalPages":2}
                        """, MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(org.hamcrest.Matchers.containsString("/viajes?")))
                .andExpect(queryParam("page", "1"))
                .andRespond(withSuccess("""
                        {"content":[{"id":"v2","usuarioId":"u1","zonaDestinoId":"z1","estado":"finalizado",
                                     "inicioEn":"2026-02-02T10:00:00Z","finEn":"2026-02-02T10:10:00Z"}],
                         "totalElements":2,"totalPages":2}
                        """, MediaType.APPLICATION_JSON));

        var viajes = adaptador.consultarViajesUsuarioMes("u1", YearMonth.of(2026, 2));

        assertEquals(2, viajes.size());
        assertEquals("v1", viajes.get(0).id());
        assertEquals("v2", viajes.get(1).id());
        servidor.verify();
    }

    @Test
    void paginaSinContenidoSeRechazaYErroresDelServicioSeMapean() {
        servidor.expect(requestTo(org.hamcrest.Matchers.containsString("/viajes?")))
                .andRespond(withSuccess(
                        "{\"content\":null,\"totalElements\":0,\"totalPages\":1}",
                        MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(BASE_URL + "/viajes/v1"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        LiquidationException respuestaInvalida = assertThrows(
                LiquidationException.class,
                () -> adaptador.consultarViajesUsuarioMes("u1", YearMonth.of(2026, 2))
        );
        assertEquals("respuesta_viajes_invalida", respuestaInvalida.getCodigo());

        LiquidationException fallo = assertThrows(
                LiquidationException.class,
                () -> adaptador.consultarViaje("v1")
        );
        assertEquals("servicio_externo_no_disponible", fallo.getCodigo());
        servidor.verify();
    }

    @Test
    void viajeInexistenteONoNumericoDevuelveNull() {
        servidor.expect(requestTo(BASE_URL + "/viajes/999"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        servidor.expect(requestTo(BASE_URL + "/viajes/v1"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertEquals(null, adaptador.consultarViaje("999"));
        assertEquals(null, adaptador.consultarViaje("v1"));
        servidor.verify();
    }
}
