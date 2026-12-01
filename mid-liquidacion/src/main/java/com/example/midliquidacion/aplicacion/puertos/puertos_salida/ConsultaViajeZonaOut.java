package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import java.time.YearMonth;
import java.util.List;

//Interfaz de consulta API Viajes y Zonas

import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ZonaResponse;


public interface ConsultaViajeZonaOut {

    ViajesResponse consultarViaje(String viajeId);

    ZonaResponse consultarZona(String zonaId);

    boolean esPrimerViaje(String usuarioId);

    List<ViajesResponse> consultarViajesUsuarioMes(String usuarioId, YearMonth anioMes);

}