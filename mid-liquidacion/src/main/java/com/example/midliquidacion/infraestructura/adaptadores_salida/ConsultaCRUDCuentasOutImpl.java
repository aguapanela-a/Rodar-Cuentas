package com.example.midliquidacion.infraestructura.adaptadores_salida;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.dominio.modelos.out.response.BilleteraResponse;
import com.example.midliquidacion.dominio.modelos.out.response.HistorialMovimientosResponse;
import com.example.midliquidacion.dominio.modelos.out.response.LiquidacionPorViajeResponse;
import com.example.midliquidacion.dominio.modelos.Usuario;
import com.example.midliquidacion.infraestructura.DTOs.RespuestaUsuarioDTO;

@Component 
public class ConsultaCRUDCuentasOutImpl implements ConsultaCRUDCuentasOut {


    private final RestClient cuentasRestClient;

    public ConsultaCRUDCuentasOutImpl(@Qualifier("cuentasRestClient") RestClient cuentasRestClient) {
        this.cuentasRestClient = cuentasRestClient;
    }

    @Override
    public List<LiquidacionPorViajeResponse> consultarViaje(String usuarioId) {
        try {
            
            List<LiquidacionPorViajeResponse> liquidaciones =
                cuentasRestClient.get()
                    .uri("/usuarios/{usuarioId}/liquidaciones", usuarioId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<
                        List<LiquidacionPorViajeResponse>>() {});

            return liquidaciones != null ? liquidaciones : List.of();

        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de consultar liquidaciones rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de consultar liquidaciones presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio consulta de liquidaciones no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio consulta de liquidaciones"
            );
        }
    }

    @Override
    public HistorialMovimientosResponse consultarMovimientos(String usuarioId) {
        try{

            return cuentasRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/usuarios/{usuarioId}/movimientos")
                        .queryParam("tipo", "debito")
                        .queryParam("pagina", 1)
                        .queryParam("tamano", 100)
                        .build(usuarioId))
                .retrieve()
                .body(HistorialMovimientosResponse.class);

        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de consultar movimientos rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de consultar movimientos presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio consulta de movimientos no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio consulta de movimientos"
            );
        }
    }

    @Override
    public void actualizarEstadoLiquidacion(
            String liquidacionId, String estado) {
        try{

            cuentasRestClient.patch()
                    .uri("/liquidaciones/{liquidacionId}", liquidacionId)
                    .body(Map.of("estado", estado))
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de actualizar liquidación rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de actualizar liquidación presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio actualización de liquidación no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio de actualización de liquidación"
            );
        }
    }

    @Override
    public BilleteraResponse consultarSaldo(String usuarioId) {

        try {
            return cuentasRestClient.get()
                .uri("/usuarios/{usuarioId}/billetera", usuarioId)
                .retrieve()
                .body(BilleteraResponse.class);

        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de consultar saldo rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de consultar saldo presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio consulta de saldo no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio consulta de saldo"
            );
        }
    }

    @Override
    public Optional<Usuario> obtenerUsuario(String cedula) {
        RespuestaUsuarioDTO respuesta;
        try {
            respuesta = cuentasRestClient.get()
                    .uri("/usuarios/{cedula}", cedula)
                    .retrieve()
                    .body(RespuestaUsuarioDTO.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }

        if (respuesta == null || respuesta.toUsuario() == null) {
            return Optional.empty();
        }

        return Optional.of(respuesta.toUsuario());
    }
    
}
