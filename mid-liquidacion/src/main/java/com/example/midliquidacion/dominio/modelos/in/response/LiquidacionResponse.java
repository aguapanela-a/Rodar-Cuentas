package com.example.midliquidacion.dominio.modelos.in.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LiquidacionResponse {
    private String viajeId;
    private BigDecimal tarifaBase;
    private BigDecimal recargo;
    private BigDecimal descuento;
    private BigDecimal total;
    private BigDecimal saldoRestante;
    private String estadoFinal;
}