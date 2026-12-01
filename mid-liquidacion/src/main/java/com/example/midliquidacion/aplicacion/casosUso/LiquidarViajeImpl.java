package com.example.midliquidacion.aplicacion.casosUso;

import java.math.BigDecimal;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.LiquidarViajeIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ActualizarLiquidacionOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.RegistrarMovimientoOut;
import com.example.midliquidacion.dominio.modelos.in.response.LiquidacionResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ZonaResponse;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;
import com.example.midliquidacion.dominio.servicios.CalcularTarifa;

public class LiquidarViajeImpl implements LiquidarViajeIn {

    private final ConsultaViajeZonaOut consultaViajeZonaOut;
    private final ActualizarLiquidacionOut actualizarLiquidacionOut;
    private final RegistrarMovimientoOut registrarMovimientoOut;
    private final CalcularTarifa calcularTarifa;
    private final CalcularMinutos calcularMinutos;

    public LiquidarViajeImpl(
            ConsultaViajeZonaOut consultaViajeZonaOut,
            ActualizarLiquidacionOut actualizarLiquidacionOut,
            RegistrarMovimientoOut registrarMovimientoOut,
            CalcularTarifa calcularTarifa,
            CalcularMinutos calcularMinutos
    ) {
        this.consultaViajeZonaOut = consultaViajeZonaOut;
        this.actualizarLiquidacionOut = actualizarLiquidacionOut;
        this.registrarMovimientoOut = registrarMovimientoOut;
        this.calcularTarifa = calcularTarifa;
        this.calcularMinutos = calcularMinutos;
    }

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

        //TODO: Esto es conexion API Nicolas

        // List<LiquidacionPorViajeResponse> liquidaciones =
        //         .consultarLiquidaciones(viaje.usuarioId());

        // LiquidacionPorViajeResponse liquidacionPendiente =
        //         liquidaciones.stream()
        //                 .filter(l -> viajeId.equals(l.viajeId()))
        //                 .findFirst()
        //                 .orElseThrow(() -> new IllegalStateException(
        //                         "No se encontró la liquidación del viaje"
        //                 ));

        // if (!"pendiente".equalsIgnoreCase(liquidacionPendiente.estado())) {
        //     throw new IllegalStateException(
        //             "La liquidación del viaje ya fue procesada"
        //     );
        // }

        //TODO: Confirmar que el movimiento no exista con el viajeId y si ya se cobró, cambiar el estado
        //TODO: Meterle códigos de respuesta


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