package com.example.midliquidacion.infraestructura.DTOs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MovimientoRegistroRequestDTO {

    private String tipo;
    private Long monto;
    private String referencia;
    private String descripcion;
}
