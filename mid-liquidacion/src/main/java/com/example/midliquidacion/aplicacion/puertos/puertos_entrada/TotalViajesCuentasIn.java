package com.example.midliquidacion.aplicacion.puertos.puertos_entrada;

//Interfaz para liquidar el viaje

import java.time.OffsetDateTime;

import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;


public interface TotalViajesCuentasIn {
    TotalViajesMesResponse consultarTotalViajesMes(String viajeId, OffsetDateTime anioMes);
}
