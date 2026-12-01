package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import java.util.List;

import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;


public interface ConsultaCRUDCuentasOut {

    List<LiquidacionPorViajeResponse> consultarViaje(String usuarioId);

    HistorialMovimientosResponse consultarMovimientos(String referencia); 

    void actualizarEstadoLiquidacion(String liquidacionId, String estado);

}