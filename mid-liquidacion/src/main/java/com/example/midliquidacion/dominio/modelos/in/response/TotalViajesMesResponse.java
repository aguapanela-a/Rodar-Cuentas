package com.example.midliquidacion.dominio.modelos.in.response;

import java.math.BigDecimal;

import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TotalViajesMesResponse {
    private int cantidadViajes;
    private BigDecimal minutosTotales;
    private BigDecimal gastoTotal;
    private ViajesResponse viajeMasCaro;
}