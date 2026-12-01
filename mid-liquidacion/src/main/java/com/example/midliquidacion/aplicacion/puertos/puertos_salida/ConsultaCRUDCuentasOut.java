package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

//Interfaz de consulta API Viajes y Zonas

import java.util.List;

import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;


public interface ConsultaCRUDCuentasOut {

    List<LiquidacionPorViajeResponse> consultarViaje(String usuarioId);

}