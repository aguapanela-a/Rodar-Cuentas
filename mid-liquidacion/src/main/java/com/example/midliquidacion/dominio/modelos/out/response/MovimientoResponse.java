package com.example.midliquidacion.dominio.modelos.out.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MovimientoResponse {

    private Integer monto;
    private String tipo;
    private String referencia;
    private String creadoEn;
}