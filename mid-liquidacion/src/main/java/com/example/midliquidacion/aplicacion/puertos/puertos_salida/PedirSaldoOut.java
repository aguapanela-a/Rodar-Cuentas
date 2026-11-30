package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import com.example.midliquidacion.dominio.modelos.response.BilleteraResponse;

public interface PedirSaldoOut {

    BilleteraResponse consultarBilletera(String usuarioId);
}