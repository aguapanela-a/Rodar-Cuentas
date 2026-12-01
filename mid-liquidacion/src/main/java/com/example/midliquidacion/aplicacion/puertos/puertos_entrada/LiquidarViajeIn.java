package com.example.midliquidacion.aplicacion.puertos.puertos_entrada;

//Interfaz para liquidar el viaje

import com.example.midliquidacion.dominio.modelos.in.response.LiquidacionResponse;

public interface LiquidarViajeIn {
    LiquidacionResponse liquidarViaje(String viajeId);
}
