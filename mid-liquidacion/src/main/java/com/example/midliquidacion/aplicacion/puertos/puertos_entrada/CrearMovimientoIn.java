package com.example.midliquidacion.aplicacion.puertos.puertos_entrada;

import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;

import java.math.BigDecimal;

public interface CrearMovimientoIn {
    MoviemientoSalidaDTO crearMovimiento(String cedula, String tipoMovimiento, String referencia, BigDecimal monto);
}