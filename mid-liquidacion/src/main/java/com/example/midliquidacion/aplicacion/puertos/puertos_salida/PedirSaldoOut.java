package com.example.midliquidacion.aplicacion.puertos.puertos_salida;

import com.example.midliquidacion.dominio.modelos.Billetera;

public interface PedirSaldoOut {

    Billetera consultarBilletera(String usuarioId);
}