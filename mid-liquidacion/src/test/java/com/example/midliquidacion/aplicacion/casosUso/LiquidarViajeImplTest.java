package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.RegistrarMovimientoOut;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.dominio.modelos.in.response.LiquidacionResponse;
import com.example.midliquidacion.dominio.modelos.out.response.BilleteraResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;
import com.example.midliquidacion.dominio.modelos.out.response.MovimientoResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ZonaResponse;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;
import com.example.midliquidacion.dominio.servicios.CalcularTarifa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class LiquidarViajeImplTest {

    private static final String VIAJE_ID = "viaje-1";
    private static final String USUARIO_ID = "usuario-1";
    private static final String LIQUIDACION_ID = "liquidacion-1";

    private final ConsultaViajeZonaOut viajes = mock(ConsultaViajeZonaOut.class);
    private final ConsultaCRUDCuentasOut cuentas = mock(ConsultaCRUDCuentasOut.class);
    private final RegistrarMovimientoOut movimientos = mock(RegistrarMovimientoOut.class);
    private final LiquidarViajeImpl caso = new LiquidarViajeImpl(
            viajes, movimientos, new CalcularTarifa(), new CalcularMinutos(), cuentas);
    private final ViajesResponse viaje = new ViajesResponse(
            VIAJE_ID,
            USUARIO_ID,
            "zona-1",
            "finalizado",
            OffsetDateTime.parse("2026-02-01T10:00:00Z"),
            OffsetDateTime.parse("2026-02-01T10:10:00Z")
    );

    @BeforeEach
    void prepararDependencias() {
        when(viajes.consultarViaje(VIAJE_ID)).thenReturn(viaje);
        when(cuentas.consultarViaje(USUARIO_ID)).thenReturn(List.of(liquidacion("pendiente")));
        when(viajes.consultarZona("zona-1")).thenReturn(new ZonaResponse("recargo"));
        when(viajes.esPrimerViaje(USUARIO_ID)).thenReturn(true);
        when(cuentas.consultarMovimientos(USUARIO_ID)).thenReturn(historial(List.of()));
        when(cuentas.consultarSaldo(USUARIO_ID))
                .thenReturn(new BilleteraResponse(USUARIO_ID, new BigDecimal("5000"), "COP"));
    }

    @Test
    void liquidaViajeCalculaTotalRegistraDebitoYCambiaEstado() {
        LiquidacionResponse respuesta = caso.liquidarViaje(VIAJE_ID);

        assertEquals(VIAJE_ID, respuesta.getViajeId());
        assertEquals(new BigDecimal("4500"), respuesta.getTarifaBase());
        assertEquals(new BigDecimal("900.0"), respuesta.getRecargo());
        assertEquals(new BigDecimal("2250.0"), respuesta.getDescuento());
        assertEquals(new BigDecimal("3150.0"), respuesta.getTotal());
        assertEquals(new BigDecimal("1850.0"), respuesta.getSaldoRestante());
        verify(movimientos).registrarDebito(
                USUARIO_ID,
                new BigDecimal("3150.0"),
                VIAJE_ID,
                "Liquidación del viaje " + VIAJE_ID
        );
        verify(cuentas).actualizarEstadoLiquidacion(LIQUIDACION_ID, "realizada");
    }

    @Test
    void viajeNoFinalizadoNoContinuaElFlujo() {
        when(viajes.consultarViaje(VIAJE_ID)).thenReturn(new ViajesResponse(
                VIAJE_ID, USUARIO_ID, "zona-1", "en_curso",
                viaje.inicioEn(), viaje.finEn()
        ));

        LiquidationException error = assertThrows(
                LiquidationException.class,
                () -> caso.liquidarViaje(VIAJE_ID)
        );

        assertEquals("viaje_no_finalizado", error.getCodigo());
        verifyNoInteractions(cuentas, movimientos);
        verify(viajes).consultarViaje(VIAJE_ID);
    }

    @Test
    void saldoInsuficienteNoRegistraDebitoNiCambiaLiquidacion() {
        when(cuentas.consultarSaldo(USUARIO_ID))
                .thenReturn(new BilleteraResponse(USUARIO_ID, new BigDecimal("100"), "COP"));

        LiquidationException error = assertThrows(
                LiquidationException.class,
                () -> caso.liquidarViaje(VIAJE_ID)
        );

        assertEquals("saldo_insuficiente", error.getCodigo());
        verifyNoInteractions(movimientos);
        verify(cuentas, never()).actualizarEstadoLiquidacion(anyString(), anyString());
    }

    @Test
    void debitoExistenteEvitaDuplicarMovimientoPeroCompletaLiquidacion() {
        when(cuentas.consultarMovimientos(USUARIO_ID)).thenReturn(historial(List.of(
                new MovimientoResponse(2450L, "debito", VIAJE_ID, "2026-02-01T10:10:00Z")
        )));

        LiquidacionResponse respuesta = caso.liquidarViaje(VIAJE_ID);

        assertEquals(new BigDecimal("5000"), respuesta.getSaldoRestante());
        verifyNoInteractions(movimientos);
        verify(cuentas).actualizarEstadoLiquidacion(LIQUIDACION_ID, "realizada");
    }

    @Test
    void viajeQueTerminaFueraDeZonasNoTieneRecargoNiConsultaZona() {
        when(viajes.consultarViaje(VIAJE_ID)).thenReturn(new ViajesResponse(
                VIAJE_ID, USUARIO_ID, null, "finalizado",
                OffsetDateTime.parse("2026-02-01T10:00:00Z"),
                OffsetDateTime.parse("2026-02-01T10:10:00Z")));

        LiquidacionResponse respuesta = caso.liquidarViaje(VIAJE_ID);

        assertEquals(new BigDecimal("4500"), respuesta.getTarifaBase());
        assertEquals(BigDecimal.ZERO, respuesta.getRecargo());
        verify(viajes, never()).consultarZona(any());
    }

    private static LiquidacionPorViajeResponse liquidacion(String estado) {
        return new LiquidacionPorViajeResponse(LIQUIDACION_ID, VIAJE_ID, USUARIO_ID, estado);
    }

    private static HistorialMovimientosResponse historial(List<MovimientoResponse> datos) {
        return new HistorialMovimientosResponse(USUARIO_ID, 1, 100, datos.size(), datos);
    }
}
