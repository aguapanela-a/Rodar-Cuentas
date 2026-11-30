package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import java.math.BigDecimal;

import com.example.midliquidacion.dominio.modelos.response.MovimientoResponse;

public interface RegistrarMovimientoOut {

    MovimientoResponse registrarDebito(
            String usuarioId,
            BigDecimal monto,
            String referencia,
            String descripcion
    );
}