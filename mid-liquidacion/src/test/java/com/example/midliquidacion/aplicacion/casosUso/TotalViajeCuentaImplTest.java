package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.MovimientoResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.Usuario;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TotalViajeCuentaImplTest {

    private final ConsultaViajeZonaOut viajes = mock(ConsultaViajeZonaOut.class);
    private final ConsultaCRUDCuentasOut cuentas = mock(ConsultaCRUDCuentasOut.class);
    private final TotalViajeCuentaImpl caso =
            new TotalViajeCuentaImpl(viajes, new CalcularMinutos(), cuentas);
    private final YearMonth mes = YearMonth.of(2026, 2);

    @BeforeEach
    void usuarioExiste() {
        when(cuentas.obtenerUsuario("u1")).thenReturn(Optional.of(new Usuario("u1", "Ana")));
    }

    @Test
    void usuarioInexistenteResponde404() {
        when(cuentas.obtenerUsuario("u1")).thenReturn(Optional.empty());

        LiquidationException error = assertThrows(
                LiquidationException.class,
                () -> caso.consultarTotalViajesMes("u1", mes)
        );

        assertEquals("usuario_no_encontrado", error.getCodigo());
        verifyNoInteractions(viajes);
    }

    @Test
    void soloCuentaViajesFinalizados() {
        ViajesResponse enCurso = new ViajesResponse("v9", "u1", null, "iniciado",
                OffsetDateTime.parse("2026-02-01T10:00:00Z"), null);
        when(viajes.consultarViajesUsuarioMes("u1", mes))
                .thenReturn(List.of(viaje("v1", 10), enCurso));
        when(cuentas.consultarMovimientos("u1")).thenReturn(new HistorialMovimientosResponse(
                "u1", 1, 100, 1, List.of(new MovimientoResponse(2000L, "debito", "v1", ""))));

        TotalViajesMesResponse respuesta = caso.consultarTotalViajesMes("u1", mes);

        assertEquals(1, respuesta.getCantidadViajes());
        assertEquals(new BigDecimal("10"), respuesta.getMinutosTotales());
        assertEquals(new BigDecimal("2000"), respuesta.getGastoTotal());
    }

    @Test
    void sumaMinutosYSoloDebitosDeViajesDelMes() {
        ViajesResponse viajeCorto = viaje("v1", 10);
        ViajesResponse viajeLargo = viaje("v2", 20);
        when(viajes.consultarViajesUsuarioMes("u1", mes))
                .thenReturn(List.of(viajeCorto, viajeLargo));
        when(cuentas.consultarMovimientos("u1")).thenReturn(new HistorialMovimientosResponse(
                "u1",
                1,
                100,
                3,
                List.of(
                        new MovimientoResponse(2000L, "debito", "v1", ""),
                        new MovimientoResponse(3000L, "DEBITO", "v2", ""),
                        new MovimientoResponse(50000L, "recarga", "v2", ""),
                        new MovimientoResponse(90000L, "debito", "otro-viaje", "")
                )
        ));

        TotalViajesMesResponse respuesta = caso.consultarTotalViajesMes("u1", mes);

        assertEquals(2, respuesta.getCantidadViajes());
        assertEquals(new BigDecimal("30"), respuesta.getMinutosTotales());
        assertEquals(new BigDecimal("5000"), respuesta.getGastoTotal());
        assertSame(viajeLargo, respuesta.getViajeMasCaro());
        verify(viajes).consultarViajesUsuarioMes("u1", mes);
        verify(cuentas).consultarMovimientos("u1");
    }

    @Test
    void mesSinViajesDevuelveCerosSinConsultarMovimientos() {
        when(viajes.consultarViajesUsuarioMes("u1", mes)).thenReturn(List.of());

        TotalViajesMesResponse respuesta = caso.consultarTotalViajesMes("u1", mes);

        assertEquals(0, respuesta.getCantidadViajes());
        assertEquals(BigDecimal.ZERO, respuesta.getMinutosTotales());
        assertEquals(BigDecimal.ZERO, respuesta.getGastoTotal());
        assertEquals(null, respuesta.getViajeMasCaro());
        verify(cuentas, never()).consultarMovimientos(anyString());
    }

    @Test
    void viajeSinFechasSeRechazaAntesDeConsultarMovimientos() {
        when(viajes.consultarViajesUsuarioMes("u1", mes))
                .thenReturn(List.of(new ViajesResponse("v1", "u1", "z1", "finalizado", null, null)));

        LiquidationException error = assertThrows(
                LiquidationException.class,
                () -> caso.consultarTotalViajesMes("u1", mes)
        );

        assertEquals("viaje_invalido", error.getCodigo());
        verify(cuentas, never()).consultarMovimientos(anyString());
    }

    @Test
    void historialNuloSeTrataComoRespuestaExternaInvalida() {
        when(viajes.consultarViajesUsuarioMes("u1", mes)).thenReturn(List.of(viaje("v1", 10)));
        when(cuentas.consultarMovimientos("u1")).thenReturn(null);

        LiquidationException error = assertThrows(
                LiquidationException.class,
                () -> caso.consultarTotalViajesMes("u1", mes)
        );

        assertEquals("respuesta_movimientos_invalida", error.getCodigo());
    }

    private static ViajesResponse viaje(String id, int minutos) {
        OffsetDateTime inicio = OffsetDateTime.parse("2026-02-01T10:00:00Z");
        return new ViajesResponse(
                id,
                "u1",
                "z1",
                "finalizado",
                inicio,
                inicio.plusMinutes(minutos)
        );
    }
}
