package com.example.midliquidacion.infraestructura.adaptadores_salida;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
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
    
}
