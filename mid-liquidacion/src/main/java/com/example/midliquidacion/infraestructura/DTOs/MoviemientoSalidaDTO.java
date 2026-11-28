package com.example.midliquidacion.infraestructura.DTOs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MoviemientoSalidaDTO {
    private String cedula;
    private String tipo;
    private BigDecimal monto;
    private String referencia;
    private LocalDateTime creadoEn;
}