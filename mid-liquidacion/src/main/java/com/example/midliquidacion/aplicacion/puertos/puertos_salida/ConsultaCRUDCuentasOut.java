package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import java.util.List;
import java.util.Optional;

import com.example.midliquidacion.dominio.modelos.Usuario;
import com.example.midliquidacion.dominio.modelos.out.response.BilleteraResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;


public interface ConsultaCRUDCuentasOut {

    List<LiquidacionPorViajeResponse> consultarViaje(String usuarioId);

    HistorialMovimientosResponse consultarMovimientos(String referencia); 

    void actualizarEstadoLiquidacion(String liquidacionId, String estado);

    BilleteraResponse consultarSaldo(String usuarioId);

    Optional<Usuario> obtenerUsuario(String cedula);


}