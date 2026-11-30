package com.example.midliquidacion.dominio.modelos.response;

import java.math.BigDecimal;

public record MovimientoResponse(
        String id,
        String cedula,
        String tipo,
        BigDecimal monto,
        String referencia
) {}