package com.example.midliquidacion.infraestructura.adaptadores_salida;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.dominio.modelos.Movimiento;
import org.springframework.stereotype.Service;

@Service
public class CrearMovimientoOutImpl implements CrearMovimientoOut {

    @Override
    public void crearMovimiento(Movimiento movimiento) {



    }
    // estos implementan los puertos de salida
    // son las que se comunican con el exterior, en este caso, el CRUD y la pasarela de pagos
}
