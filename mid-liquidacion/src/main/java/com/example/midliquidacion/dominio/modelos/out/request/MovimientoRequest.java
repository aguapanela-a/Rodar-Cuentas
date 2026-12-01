package com.example.midliquidacion.dominio.modelos.out.request;

import java.math.BigDecimal;

public record MovimientoRequest(
        String id,
        String cedula,
        String tipo,
        BigDecimal monto,
        String referencia
) {}