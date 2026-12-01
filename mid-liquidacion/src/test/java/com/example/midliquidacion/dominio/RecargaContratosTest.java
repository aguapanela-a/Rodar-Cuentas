package com.example.midliquidacion.dominio;

import com.example.midliquidacion.dominio.excepciones.BusinessException;
import com.example.midliquidacion.dominio.modelos.Movimiento;
import com.example.midliquidacion.dominio.modelos.ResultadoPago;
import com.example.midliquidacion.dominio.servicios.VerificarRecarga;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecargaContratosTest {
    @Test
    void validaMontosPositivosYRechazaInvalidos() {
        VerificarRecarga verificador = new VerificarRecarga();
        assertTrue(verificador.verificar(new BigDecimal("1.00")));
        assertTrue(verificador.verificar(new BigDecimal("1E+3")));
        for (BigDecimal valor : new BigDecimal[]{null, BigDecimal.ZERO, new BigDecimal("-0.01")}) {
            BusinessException error = assertThrows(BusinessException.class, () -> verificador.verificar(valor));
            assertEquals("400: monto invalido", error.getCodigo());
            assertEquals("el monto debe ser positivo", error.getMessage());
        }
        BusinessException fraccion = assertThrows(BusinessException.class,
                () -> verificador.verificar(new BigDecimal("1.01")));
        assertEquals("400: monto invalido", fraccion.getCodigo());
        assertEquals("el monto debe ser entero en pesos COP", fraccion.getMessage());
    }

    @Test
    void construyeMovimientoYConservaReferenciaDePago() {
        LocalDateTime fecha = LocalDateTime.of(2026, 1, 2, 3, 4);
        BigDecimal monto = new BigDecimal("1.25");
        Movimiento movimiento = Movimiento.builder().usuario_id("123456789").tipo("recarga")
                .monto(monto).referencia("ref").creadoEn(fecha).build();
        assertEquals("123456789", movimiento.getUsuario_id());
        assertEquals("recarga", movimiento.getTipo());
        assertEquals(monto, movimiento.getMonto());
        assertEquals("ref", movimiento.getReferencia());
        assertEquals(fecha, movimiento.getCreadoEn());
        assertNull(new Movimiento().getUsuario_id());
        assertEquals(monto, new Movimiento("123456789", "recarga", monto, "ref", fecha).getMonto());

        ResultadoPago resultado = new ResultadoPago(true, "https://checkout.example/sesion");
        assertTrue(resultado.isExitoso());
        assertEquals("https://checkout.example/sesion", resultado.getUrl());
        assertNull(new ResultadoPago(false, null).getUrl());
    }
}