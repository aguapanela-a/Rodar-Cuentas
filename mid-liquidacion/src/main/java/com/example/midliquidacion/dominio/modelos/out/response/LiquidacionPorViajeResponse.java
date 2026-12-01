package com.example.midliquidacion.dominio.modelos.out.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LiquidacionPorViajeResponse {

    private String id;
    private String referencia;
    private String cedula;
    private String estado;
}