package com.example.midliquidacion.infraestructura.adaptadores_salida;

import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.dominio.modelos.out.response.BilleteraResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;

@Component 
public class ConsultaCRUDCuentasOutImpl implements ConsultaCRUDCuentasOut {

    private final RestClient restClient;

    public ConsultaCRUDCuentasOutImpl(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<LiquidacionPorViajeResponse> consultarViaje(String usuarioId) {
        List<LiquidacionPorViajeResponse> liquidaciones =
            restClient.get()
                .uri("/usuarios/{usuarioId}/liquidaciones", usuarioId)
                .retrieve()
                .body(new ParameterizedTypeReference<
                    List<LiquidacionPorViajeResponse>>() {});

        return liquidaciones != null ? liquidaciones : List.of();
    }

    @Override
    public HistorialMovimientosResponse consultarMovimientos(String usuarioId) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/usuarios/{usuarioId}/movimientos")
                        .queryParam("tipo", "debito")
                        .queryParam("pagina", 1)
                        .queryParam("tamano", 100)
                        .build(usuarioId))
                .retrieve()
                .body(HistorialMovimientosResponse.class);
    }

    @Override
    public void actualizarEstadoLiquidacion(
            String liquidacionId, String estado) {

        restClient.patch()
                .uri("/liquidaciones/{liquidacionId}", liquidacionId)
                .body(Map.of("estado", estado))
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public BilleteraResponse consultarSaldo(String usuarioId){
        return restClient.get()
                .uri("/usuarios/{id}/billetera", usuarioId)
                .retrieve()
                .body(BilleteraResponse.class);
    }
    
}
