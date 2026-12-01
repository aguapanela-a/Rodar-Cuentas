package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import java.math.BigDecimal;

import com.example.midliquidacion.dominio.modelos.out.request.MovimientoRequest;

public interface RegistrarMovimientoOut {

    MovimientoRequest registrarDebito(
            String usuarioId,
            BigDecimal monto,
            String referencia,
            String descripcion
    );
}