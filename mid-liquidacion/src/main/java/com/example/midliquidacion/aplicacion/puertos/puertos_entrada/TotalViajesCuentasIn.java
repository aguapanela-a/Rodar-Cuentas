package com.example.midliquidacion.aplicacion.puertos.puertos_entrada;

//Interfaz para liquidar el viaje

import java.time.YearMonth;

import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;


public interface TotalViajesCuentasIn {
    TotalViajesMesResponse consultarTotalViajesMes(String userId, YearMonth anioMes);
}
