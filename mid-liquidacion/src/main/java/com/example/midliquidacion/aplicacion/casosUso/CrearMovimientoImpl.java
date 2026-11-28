package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.dominio.modelos.Movimiento;
import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;

import java.math.BigDecimal;
import java.time.LocalDateTime;


//clases Orquetadoras SI PUEDE USAR SPRINGBOOT

public class CrearMovimientoImpl implements CrearMovimientoIn {


    private final CrearMovimientoOut crearMovimientoOut;

    public CrearMovimientoImpl(CrearMovimientoOut crearMovimientoOut) {
        this.crearMovimientoOut = crearMovimientoOut;
    }

    @Override
    public MoviemientoSalidaDTO crearMovimiento(String cedula, String tipoMovimiento, String referencia, BigDecimal monto) {

        // validar que el tipo de movimiento sea correcto
        if (!TipoMovimiento.valueOf(tipoMovimiento.toUpperCase()).name().equals(tipoMovimiento.toUpperCase())) {
            throw new IllegalArgumentException("Tipo de movimiento inválido: " + tipoMovimiento);
        }

        //crea objeto pojo movimiento
        Movimiento movimiento = new Movimiento(cedula, tipoMovimiento,monto, referencia, LocalDateTime.now());

        // crear el movimiento llamando al puerto de salida
        crearMovimientoOut.crearMovimiento(movimiento);

        //retorna la info del movimiento
        return MoviemientoSalidaDTO.builder()
                .usuario_id(cedula)
                .tipo(tipoMovimiento)
                .monto(monto)
                .referencia(referencia)
                .build();
    }

    private enum TipoMovimiento {
        DEBITO,
        RECARGA
    }

}