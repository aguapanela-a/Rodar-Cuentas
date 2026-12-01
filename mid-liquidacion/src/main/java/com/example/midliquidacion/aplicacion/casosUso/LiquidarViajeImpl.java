package com.example.midliquidacion.aplicacion.casosUso;

import java.math.BigDecimal;
import java.util.List;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.LiquidarViajeIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.RegistrarMovimientoOut;
import com.example.midliquidacion.dominio.modelos.in.response.LiquidacionResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ZonaResponse;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;
import com.example.midliquidacion.dominio.servicios.CalcularTarifa;

public class LiquidarViajeImpl implements LiquidarViajeIn {

    private final ConsultaViajeZonaOut consultaViajeZonaOut;
    private final RegistrarMovimientoOut registrarMovimientoOut;
    private final CalcularTarifa calcularTarifa;
    private final CalcularMinutos calcularMinutos;
    private final ConsultaCRUDCuentasOut consultaCRUDCuentasOut;

    public LiquidarViajeImpl(
            ConsultaViajeZonaOut consultaViajeZonaOut,
            RegistrarMovimientoOut registrarMovimientoOut,
            CalcularTarifa calcularTarifa,
            CalcularMinutos calcularMinutos,
            ConsultaCRUDCuentasOut consultaCRUDCuentasOut
    ) {
        this.consultaViajeZonaOut = consultaViajeZonaOut;
        this.registrarMovimientoOut = registrarMovimientoOut;
        this.calcularTarifa = calcularTarifa;
        this.calcularMinutos = calcularMinutos;
        this.consultaCRUDCuentasOut = consultaCRUDCuentasOut;
    }



        //TODO: Meterle códigos de respuesta
    @Override
    public LiquidacionResponse liquidarViaje(String viajeId) {

        // 1. Consultar y validar viaje
        ViajesResponse viaje = consultaViajeZonaOut.consultarViaje(viajeId);

        if (viaje == null) {
            throw new IllegalArgumentException("El viaje no existe");
        }

        if (!"finalizado".equalsIgnoreCase(viaje.estado())) {
            throw new IllegalStateException(
                    "No se puede liquidar un viaje que no ha finalizado"
            );
        }


        // 2. Buscar la liquidación correspondiente

        List<LiquidacionPorViajeResponse> liquidaciones = consultaCRUDCuentasOut.consultarViaje(viaje.usuarioId());

        // Buscar la liquidación correspondiente al viaje
        LiquidacionPorViajeResponse liquidacionPendiente =
            liquidaciones.stream()
                .filter(l -> viajeId.equals(l.getReferencia()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró la liquidación del viaje"
                ));

        // Validar que la liquidación esté pendiente
        if (!"pendiente".equalsIgnoreCase(liquidacionPendiente.getEstado())) {
            throw new IllegalStateException(
                "La liquidación del viaje ya fue procesada"
            );
        }


        // 3. Calcular duración
        BigDecimal minutos = calcularMinutos.calcularMinutos(
                viaje.inicioEn(),
                viaje.finEn()
        );

        // 4. Consultar zona
        ZonaResponse zona =
                consultaViajeZonaOut.consultarZona(viaje.zonaDestinoId());

        if (zona == null) {
            throw new IllegalStateException(
                    "No se encontró la información de la zona del viaje"
            );
        }

        // 5. Calcular tarifa base
        BigDecimal tarifaBase = calcularTarifa.calcularTarifa(minutos);

        // 6. Calcular recargo
        BigDecimal recargo = "recargo".equalsIgnoreCase(zona.tipo())
                ? calcularTarifa.zonaRecargo(tarifaBase)
                : BigDecimal.ZERO;

        // 7. Calcular descuento de primer viaje
        BigDecimal descuento =
                consultaViajeZonaOut.esPrimerViaje(viaje.usuarioId())
                        ? calcularTarifa.descuentoPrimerViaje(tarifaBase)
                        : BigDecimal.ZERO;

        // 8. Calcular total
        BigDecimal total = calcularTarifa.calcularPrecioFinal(
                tarifaBase,
                recargo,
                descuento
        );

        // Consultar historial de movimientos del usuario
        HistorialMovimientosResponse historial =
            consultaCRUDCuentasOut.consultarMovimientos(viaje.usuarioId());

        // Verificar si ya existe un débito asociado al viaje
        boolean movimientoEncontrado = historial != null
            && historial.getDatos() != null
            && historial.getDatos().stream()
                .anyMatch(movimiento ->
                    "debito".equalsIgnoreCase(movimiento.getTipo())
                    && viajeId.equals(movimiento.getReferencia())
                );

        // Si el movimiento existe, actualizar el estado de la liquidación
        if (movimientoEncontrado) {

            consultaCRUDCuentasOut.actualizarEstadoLiquidacion(
                liquidacionPendiente.getId(),
                "realizada"
            );

            // Retornar la misma liquidación, actualizando su estado
            liquidacionPendiente.setEstado("realizada");

            return new LiquidacionResponse(
                viajeId,
                minutos,
                tarifaBase,
                recargo,
                descuento,
                total,
                "realizada"
            );
        }

        // 9. Validar que el saldo alcance



        // 10. Registrar débito
        registrarMovimientoOut.registrarDebito(
                viaje.usuarioId(),
                total,
                viajeId,
                "Liquidación del viaje " + viajeId
        );

        // 10. Actualizar estado de la liquidación

        //TODO: Que este metodo envíe a la api de nicolas
        // LiquidacionRequest liquidacionActualizada =
        //         actualizarLiquidacionOut.actualizarEstado(
        //                 liquidacionPendiente.id(),
        //                 "realizada"
        //         );

        // 11. Consultar saldo restante y construir respuesta
        // TODO: Aquí falta integrar la consulta de saldo mediante el puerto existente.

        // return new LiquidacionResponse(
        //         viajeId,
        //         minutos,
        //         tarifaBase,
        //         recargo,
        //         descuento,
        //         total,
        //         liquidacionActualizada.estado()
        // );
        return null;
    }
}