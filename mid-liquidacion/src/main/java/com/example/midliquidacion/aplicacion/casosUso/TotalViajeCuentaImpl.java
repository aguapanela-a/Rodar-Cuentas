package com.example.midliquidacion.aplicacion.casosUso;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.MovimientoResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;

public class TotalViajeCuentaImpl implements TotalViajesCuentasIn{

    private final ConsultaViajeZonaOut consultaViajeZonaOut;
    private final CalcularMinutos calcularMinutos;
    private final ConsultaCRUDCuentasOut consultaCRUDCuentasOut;

    public TotalViajeCuentaImpl(
        ConsultaViajeZonaOut consultaViajeZonaOut,
        CalcularMinutos calcularMinutos,
        ConsultaCRUDCuentasOut consultaCRUDCuentasOut
    ){
        this.consultaViajeZonaOut = consultaViajeZonaOut;
        this.calcularMinutos = calcularMinutos;
        this.consultaCRUDCuentasOut = consultaCRUDCuentasOut;
    }

    @Override
    public TotalViajesMesResponse consultarTotalViajesMes(String userId, YearMonth anioMes) {

        //1. Conseguir de viajes, todos los viajes del usuario, en ese mes
        List<ViajesResponse> viajesUsuarioMes = consultaViajeZonaOut.consultarViajesUsuarioMes(userId, anioMes);


        if(viajesUsuarioMes == null){
            throw new LiquidationException(
                HttpStatus.NOT_FOUND,
                "viajes_no_encontrados", 
            "No se encontraron viajes relacionados al usuario");
        }

        //2. Sumar los minutos totales
        BigDecimal tiempoTotal = BigDecimal.ZERO;
        for(ViajesResponse viaje : viajesUsuarioMes){
            tiempoTotal = tiempoTotal.add(calcularMinutos.calcularMinutos(viaje.inicioEn(),viaje.finEn()));
        }

        //3. Buscar en api movimientos todos los movimientos de esos viajes
        HistorialMovimientosResponse historial =
            consultaCRUDCuentasOut.consultarMovimientos(userId);

        // 3.2 Obtener los ID de los viajes consultados
        Set<String> idsViajes = viajesUsuarioMes.stream()
            .map(ViajesResponse::id) 
            .collect(Collectors.toSet());

        // 3.3 Filtrar movimientos correspondientes a esos viajes
        List<MovimientoResponse> movimientosViajes =
            historial.getDatos().stream()
                .filter(movimiento ->
                    idsViajes.contains(movimiento.getReferencia())
                )
                .toList();


        //4. Calcular gasto Total
        BigDecimal gastoTotal = BigDecimal.ZERO;
        for(MovimientoResponse movimiento : movimientosViajes){
            gastoTotal = gastoTotal.add(BigDecimal.valueOf(movimiento.getMonto()));
        }


        //5. Definir viaje más caro
        
        //6. Enviar resultado
        return null;
    }
    
}
