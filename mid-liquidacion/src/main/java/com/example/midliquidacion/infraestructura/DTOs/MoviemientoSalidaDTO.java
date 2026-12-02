package com.example.midliquidacion.infraestructura.DTOs;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MoviemientoSalidaDTO {
    private String usuario_id;
    private String tipo;
    private BigDecimal monto;
    private String referencia;
    private LocalDateTime creadoEn;
}