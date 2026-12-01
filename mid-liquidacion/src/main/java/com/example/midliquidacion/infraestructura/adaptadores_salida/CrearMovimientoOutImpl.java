package com.example.midliquidacion.infraestructura.adaptadores_salida;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.dominio.modelos.Movimiento;
import com.example.midliquidacion.infraestructura.DTOs.MoviemientoSalidaDTO;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class CrearMovimientoOutImpl implements CrearMovimientoOut {

    private final RestClient CuentasRestClient;

    public CrearMovimientoOutImpl(@Qualifier("cuentasRestClient") RestClient CuentasRestClient) {
        this.CuentasRestClient = CuentasRestClient;
    }

    @Override
    public void crearMovimiento(Movimiento movimiento) {

        String cedula = movimiento.getUsuario_id();

        CuentasRestClient.post()
                .uri("/billeteras/{cedula}/movimientos", cedula)
                .contentType(MediaType.APPLICATION_JSON)
                .body(
                        MoviemientoSalidaDTO.builder()
                                .usuario_id(movimiento.getUsuario_id())
                                .tipo(movimiento.getTipo())
                                .monto(movimiento.getMonto())
                                .referencia(movimiento.getReferencia())
                                .creadoEn(movimiento.getCreadoEn())
                                .build()
                )
                .retrieve()
                .toBodilessEntity();


    }
    // estos implementan los puertos de salida
    // son las que se comunican con el exterior, en este caso, el CRUD y la pasarela de pagos
}
