package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;

public interface ActualizarLiquidacionOut {

    LiquidacionPorViajeResponse actualizarEstado(
            String liquidacionId,
            String estado
    );
}