package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpStatus;

public class TotalViajeCuentaImpl implements TotalViajesCuentasIn{

    private final ConsultaViajeZonaOut consultaViajeZonaOut;
    private final CalcularMinutos calcularMinutos;

    public TotalViajeCuentaImpl(
        ConsultaViajeZonaOut consultaViajeZonaOut,
        CalcularMinutos calcularMinutos
    ){
        this.consultaViajeZonaOut = consultaViajeZonaOut;
        this.calcularMinutos = calcularMinutos;
    }

    @Override
    public TotalViajesMesResponse consultarTotalViajesMes(String userId, YearMonth anioMes) {

        //1. Conseguir de viajes, todos los viajes del usuario, en ese mes
        List<ViajesResponse> viajesUsuariosMes = consultaViajeZonaOut.consultarViajesUsuarioMes(userId, anioMes);


        if(viajesUsuariosMes == null){
            throw new LiquidationException(
                HttpStatus.NOT_FOUND,
                "viajes_no_encontrados", 
            "No se encontraron viajes relacionados al usuario");
        }

        //2. Sumar los minutos totales
        BigDecimal tiempoTotal = BigDecimal.ZERO;
        for(ViajesResponse viaje : viajesUsuariosMes){
            tiempoTotal = tiempoTotal.add(calcularMinutos.calcularMinutos(viaje.inicioEn(),viaje.finEn()));
        }

        //3. Buscar en api movimientos todos los movimientos de esos viajes

        //4. Calcular gasto Total

        //5. Definir viaje más caro
        
        //6. Enviar resultado
        return null;
    }
    
}
