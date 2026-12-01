package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

//Interfaz de consulta API Viajes y Zonas

import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ZonaResponse;


public interface ConsultaViajeZonaOut {

    ViajesResponse consultarViaje(String viajeId);

    ZonaResponse consultarZona(String zonaId);

    boolean esPrimerViaje(String usuarioId);

}