package com.example.midliquidacion.infraestructura.adaptadores_salida;

import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Qualifier;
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
    
    private final RestClient viajesRestClient;

    public ConsultaViajeZonaImpl(@Qualifier("viajesRestClient") RestClient viajesRestClient) {
        this.viajesRestClient = viajesRestClient;
    }
    
    @Override
    public ViajesResponse consultarViaje(String viajeId) {
        try{
            return viajesRestClient.get()
                .uri("/viajes/{viajeId}", viajeId)
                .retrieve()
                .body(ViajesResponse.class);
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.BadRequest ex) {
            // Viajes responde 404 si no existe y 400 si el id no es numérico:
            // en ambos casos el viaje no existe (el caso de uso responde 404).
            return null;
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
            return viajesRestClient.get()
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
            PaginatedResponse<ViajesResponse> response = viajesRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/viajes")
                    .queryParam("usuarioId", usuarioId)
                    .queryParam("estado", "finalizado")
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

    @Override
    public List<ViajesResponse> consultarViajesUsuarioMes(
            String usuarioId, YearMonth anioMes) {

        try {
            // 1. Construir el intervalo de fechas del mes
            ZoneId zonaHoraria = ZoneId.of("America/Bogota");

            OffsetDateTime desde = anioMes.atDay(1)
                    .atStartOfDay(zonaHoraria)
                    .toOffsetDateTime();

            OffsetDateTime hasta = anioMes.plusMonths(1)
                    .atDay(1)
                    .atStartOfDay(zonaHoraria)
                    .toOffsetDateTime();

            // 2. Preparar la colección de viajes
            List<ViajesResponse> viajes = new ArrayList<>();

            int pagina = 0;
            int tamano = 100;
            int totalPaginas;

            // 3. Consultar todas las páginas
            do {

                int paginaActual = pagina;
                PaginatedResponse<ViajesResponse> respuesta =
                        viajesRestClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path("/viajes")
                                        .queryParam("usuarioId", usuarioId)
                                        .queryParam("desde", desde)
                                        .queryParam("hasta", hasta)
                                        .queryParam("page", paginaActual)
                                        .queryParam("size", tamano)
                                        .build())
                                .retrieve()
                                .body(new ParameterizedTypeReference<
                                        PaginatedResponse<ViajesResponse>>() {});

                // 4. Validar respuesta
                if (respuesta == null || respuesta.content() == null) {
                    throw new LiquidationException(
                            HttpStatus.BAD_GATEWAY,
                            "respuesta_viajes_invalida",
                            "No se pudo obtener una respuesta válida del servicio de viajes"
                    );
                }

                // 5. Acumular los viajes
                viajes.addAll(respuesta.content());

                totalPaginas = respuesta.totalPages() != null
                        ? respuesta.totalPages()
                        : 0;

                pagina++;

            } while (pagina < totalPaginas);

            return viajes;

        } catch (HttpServerErrorException ex) {
            throw new LiquidationException(
                    HttpStatus.BAD_GATEWAY,
                    "error_consultando_viajes",
                    "El servicio de viajes presentó un error"
            );

        } catch (ResourceAccessException ex) {
            throw new LiquidationException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "servicio_viajes_no_disponible",
                    "No fue posible conectar con el servicio de viajes"
            );

        } catch (RestClientException ex) {
            throw new LiquidationException(
                    HttpStatus.BAD_GATEWAY,
                    "error_consultando_viajes",
                    "Error al procesar la respuesta del servicio de viajes"
            );
        }
    }

}