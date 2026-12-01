package com.example.midliquidacion.infraestructura.adaptadores_salida;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.RegistrarMovimientoOut;
import com.example.midliquidacion.dominio.modelos.Movimiento;
import com.example.midliquidacion.infraestructura.DTOs.MovimientoRegistroRequestDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class CrearMovimientoOutImpl implements CrearMovimientoOut, RegistrarMovimientoOut {

    private final RestClient cuentasRestClient;

    public CrearMovimientoOutImpl(@Qualifier("cuentasRestClient") RestClient cuentasRestClient) {
        this.cuentasRestClient = cuentasRestClient;
    }

    @Override
    public void crearMovimiento(Movimiento movimiento) {
        registrar(
                movimiento.getUsuario_id(),
                movimiento.getTipo(),
                movimiento.getMonto(),
                movimiento.getReferencia(),
                null
        );
    }

    @Override
    public void registrarDebito(
            String usuarioId,
            BigDecimal monto,
            String referencia,
            String descripcion) {
        registrar(usuarioId, "debito", monto, referencia, descripcion);
    }

    private void registrar(
            String usuarioId,
            String tipo,
            BigDecimal monto,
            String referencia,
            String descripcion) {
        cuentasRestClient.post()
                .uri("/usuarios/{usuarioId}/movimientos", usuarioId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(
                        MovimientoRegistroRequestDTO.builder()
                                .tipo(tipo)
                                .monto(monto.longValueExact())
                                .referencia(referencia)
                                .descripcion(descripcion)
                                .build()
                )
                .retrieve()
                .toBodilessEntity();
    }
}
