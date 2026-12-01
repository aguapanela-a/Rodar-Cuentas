package com.example.midliquidacion.dominio.modelos.out.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LiquidacionRequest {
    private String estado;
}