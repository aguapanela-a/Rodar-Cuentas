package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;

import java.time.YearMonth;

public class TotalViajeCuentaImpl implements TotalViajesCuentasIn{

    @Override
    public TotalViajesMesResponse consultarTotalViajesMes(String userId, YearMonth anioMes) {

        //1. Conseguir de viajes, todos los viajes del usuario, en ese mes

        //2. Sumar los minutos totales

        //3. Buscar en api movimientos todos los movimientos de esos viajes

        //4. Calcular gasto Total

        //5. Definir viaje más caro
        
        //6. Enviar resultado
        return null;
    }
    
}
