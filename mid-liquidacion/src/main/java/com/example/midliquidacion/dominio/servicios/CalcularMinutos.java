package com.example.midliquidacion.dominio.servicios;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;

public class CalcularMinutos {

    public BigDecimal calcularMinutos(OffsetDateTime inicioEn, OffsetDateTime finEn){

        if (inicioEn == null || finEn == null) {
            throw new IllegalArgumentException(
                    "El viaje debe tener fecha de inicio y finalización"
            );
        }

        if (finEn.isBefore(inicioEn)) {
            throw new IllegalArgumentException(
                    "La fecha de finalización no puede ser anterior al inicio"
            );
        }

        return BigDecimal.valueOf(Duration.between(inicioEn, finEn).toMinutes());
    }
}