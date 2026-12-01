package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;

import java.time.OffsetDateTime;

public class TotalViajeCuentaImpl implements TotalViajesCuentasIn{

    @Override
    public TotalViajesMesResponse consultarTotalViajesMes(String viajeId, OffsetDateTime anioMes) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'consultarTotalViajesMes'");
    }
    
}
