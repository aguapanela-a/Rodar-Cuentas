package com.example.midliquidacion.infraestructura.adaptadores_salida;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.dominio.modelos.out.response.PaginatedResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ViajesResponse;
import com.example.midliquidacion.dominio.modelos.out.response.ZonaResponse;

//Contiene la conexion a la API de viajes y zonas

@Component
public class ConsultaViajeZonaImpl implements ConsultaViajeZonaOut {
    //TO DO: Agregar ruta API Gateway en app properties
    
    private final RestClient restClient;

    public ConsultaViajeZonaImpl(RestClient restClient) {
        this.restClient = restClient;
    }
    
    @Override
    public ViajesResponse consultarViaje(String viajeId) {
        try{
            return restClient.get()
                .uri("/viajes/{viajeId}", viajeId)
                .retrieve()
                .body(ViajesResponse.class);
        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de consultar viajes rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de consultar viajes presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio consulta de viajes no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio consulta de viajes"
            );
        }
    }

    @Override
    public ZonaResponse consultarZona(String zonaId) {

        try{
            return restClient.get()
                .uri("/zonas/{zonaId}", zonaId)
                .retrieve()
                .body(ZonaResponse.class);
        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de consultar zonas rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de consultar zonas presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio consulta de zonas no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio consulta de zonas"
            );
        }
    }

    @Override
    public boolean esPrimerViaje(String usuarioId) {

        try{
            PaginatedResponse<ViajesResponse> response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/viajes")
                    .queryParam("usuarioId", usuarioId)
                    .build())
                .retrieve()
                .body(new ParameterizedTypeReference<PaginatedResponse<ViajesResponse>>() {});

            return response == null || response.totalElements() <= 1;
        } catch (HttpClientErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_solicitud_servicio_externo",
                "El servicio de consultar viajes rechazó la solicitud"
            );

        }catch (HttpServerErrorException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "servicio_externo_no_disponible",
                "Servicio de consultar viajes presentó error procesando la solicitud"
            );

        } catch (ResourceAccessException ex) {

            throw new LiquidationException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio_externo_no_disponible",
                "Servicio consulta de viajes no disponible"
            );

        } catch (RestClientException ex) {

            throw new LiquidationException(
                HttpStatus.BAD_GATEWAY,
                "error_consultando_billetera",
                "Error al procesar respuesta del servicio consulta de viajes"
            );
        }
    }

}