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
    public TotalViajesMesResponse consultarTotalViajesMes(
            String userId, YearMonth anioMes) {

        // 1. Conseguir todos los viajes del usuario en ese mes
        List<ViajesResponse> viajesUsuarioMes =
            consultaViajeZonaOut.consultarViajesUsuarioMes(userId, anioMes);

        if (viajesUsuarioMes == null || viajesUsuarioMes.isEmpty()) {
            throw new LiquidationException(
                HttpStatus.NOT_FOUND,
                "viajes_no_encontrados",
                "No se encontraron viajes relacionados al usuario"
            );
        }

        int cantidadViajes = viajesUsuarioMes.size();

        // 2. Sumar los minutos totales
        BigDecimal tiempoTotal = BigDecimal.ZERO;

        for (ViajesResponse viaje : viajesUsuarioMes) {

            if (viaje.inicioEn() == null || viaje.finEn() == null) {
                throw new LiquidationException(
                    HttpStatus.BAD_GATEWAY,
                    "viaje_invalido",
                    "Se encontró un viaje sin fecha de inicio o finalización"
                );
            }

            tiempoTotal = tiempoTotal.add(
                calcularMinutos.calcularMinutos(
                    viaje.inicioEn(),
                    viaje.finEn()
                )
            );
        }

        // 3. Consultar movimientos del usuario
        HistorialMovimientosResponse historial =
            consultaCRUDCuentasOut.consultarMovimientos(userId);

        if (historial == null || historial.getDatos() == null) {
            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "respuesta_movimientos_invalida",
                "No se pudo obtener el historial de movimientos del usuario"
            );
        }

        // 3.1 Obtener los ID de los viajes consultados
        Set<String> idsViajes = viajesUsuarioMes.stream()
            .map(ViajesResponse::id)
            .collect(Collectors.toSet());

        // 3.2 Filtrar movimientos correspondientes a esos viajes
        List<MovimientoResponse> movimientosViajes =
            historial.getDatos().stream()
                .filter(movimiento ->
                    "debito".equalsIgnoreCase(movimiento.getTipo())
                    && idsViajes.contains(movimiento.getReferencia())
                )
                .toList();

        // 4. Calcular gasto total y determinar el viaje más caro
        BigDecimal gastoTotal = BigDecimal.ZERO;
        BigDecimal gastoMayor = BigDecimal.ZERO;
        String viajeMayorId = null;

        for (MovimientoResponse movimiento : movimientosViajes) {

            if (movimiento.getMonto() == null) {
                throw new LiquidationException(
                    HttpStatus.BAD_GATEWAY,
                    "movimiento_invalido",
                    "Se encontró un movimiento sin monto"
                );
            }

            BigDecimal gastoActual =
                BigDecimal.valueOf(movimiento.getMonto());

            gastoTotal = gastoTotal.add(gastoActual);

            if (gastoActual.compareTo(gastoMayor) > 0) {
                gastoMayor = gastoActual;
                viajeMayorId = movimiento.getReferencia();
            }
        }

        // 5. Definir viaje más caro
        final String viajeMasCaroId = viajeMayorId;

        ViajesResponse viajeMayor = viajesUsuarioMes.stream()
            .filter(viaje -> viaje.id().equals(viajeMasCaroId))
            .findFirst()
            .orElse(null);

        // 6. Enviar resultado
        return new TotalViajesMesResponse(
            cantidadViajes,
            tiempoTotal,
            gastoTotal,
            viajeMayor
        );
    }
    
}
