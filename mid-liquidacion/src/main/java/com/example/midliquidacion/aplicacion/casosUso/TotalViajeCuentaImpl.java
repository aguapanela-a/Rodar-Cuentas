package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;

import java.time.YearMonth;
import java.util.List;

public class TotalViajeCuentaImpl implements TotalViajesCuentasIn{

    private final ConsultaViajeZonaOut consultaViajeZonaOut;

    public TotalViajeCuentaImpl(ConsultaViajeZonaOut consultaViajeZonaOut){
        this.consultaViajeZonaOut = consultaViajeZonaOut;
    }

    @Override
    public TotalViajesMesResponse consultarTotalViajesMes(String userId, YearMonth anioMes) {

        //1. Conseguir de viajes, todos los viajes del usuario, en ese mes
        List<ViajesResponse> viajesUsuariosMes = consultaViajeZonaOut.consultarViajesUsuarioMes(userId, anioMes);

        //2. Sumar los minutos totales

        

        //3. Buscar en api movimientos todos los movimientos de esos viajes

        //4. Calcular gasto Total

        //5. Definir viaje más caro
        
        //6. Enviar resultado
        return null;
    }
    
}
