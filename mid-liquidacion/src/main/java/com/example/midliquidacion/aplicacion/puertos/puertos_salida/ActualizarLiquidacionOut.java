package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import com.example.midliquidacion.dominio.modelos.response.LiquidacionEstadoResponse;

public interface ActualizarLiquidacionOut {

    LiquidacionEstadoResponse actualizarEstado(
            String liquidacionId,
            String estado
    );
}