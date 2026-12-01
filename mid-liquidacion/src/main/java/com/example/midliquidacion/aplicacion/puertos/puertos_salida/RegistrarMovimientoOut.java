package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import java.math.BigDecimal;

public interface RegistrarMovimientoOut {

    void registrarDebito(
            String usuarioId,
            BigDecimal monto,
            String referencia,
            String descripcion
    );
}