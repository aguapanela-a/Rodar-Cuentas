package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.dominio.modelos.Movimiento;
import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CrearMovimientoImplTest {

    private final CrearMovimientoOut salida = mock(CrearMovimientoOut.class);
    private final CrearMovimientoImpl caso = new CrearMovimientoImpl(salida);

    @Test
    void creaMovimientoYRetornaElResumenLuegoDeRegistrar() {
        MoviemientoSalidaDTO respuesta =
                caso.crearMovimiento("123", "recarga", "pago-1", new BigDecimal("1500"));

        ArgumentCaptor<Movimiento> movimiento = ArgumentCaptor.forClass(Movimiento.class);
        verify(salida).crearMovimiento(movimiento.capture());
        assertEquals("123", movimiento.getValue().getUsuario_id());
        assertEquals("recarga", movimiento.getValue().getTipo());
        assertEquals("pago-1", movimiento.getValue().getReferencia());
        assertEquals(new BigDecimal("1500"), movimiento.getValue().getMonto());
        assertNotNull(movimiento.getValue().getCreadoEn());
        assertEquals("123", respuesta.getUsuario_id());
        assertEquals("recarga", respuesta.getTipo());
        assertEquals("pago-1", respuesta.getReferencia());
        assertEquals(new BigDecimal("1500"), respuesta.getMonto());
    }

    @Test
    void tipoDesconocidoNoLlegaAlAdaptadorDeSalida() {
        assertThrows(
                IllegalArgumentException.class,
                () -> caso.crearMovimiento("123", "transferencia", "pago-1", BigDecimal.ONE)
        );

        verifyNoInteractions(salida);
    }
}
