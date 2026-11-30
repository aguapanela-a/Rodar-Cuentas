package com.example.midliquidacion.dominio.modelos.response;

import java.math.BigDecimal;

public record BilleteraResponse(
    String cedula,
    BigDecimal saldo,
    String moneda
) {} 
