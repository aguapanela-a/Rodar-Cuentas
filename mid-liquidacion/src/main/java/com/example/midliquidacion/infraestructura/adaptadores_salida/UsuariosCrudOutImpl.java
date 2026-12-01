package com.example.midliquidacion.infraestructura.adaptadores_salida;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.midliquidacion.aplicacion.puertos.puertos_salida.UsuariosCrudOut;
import com.example.midliquidacion.dominio.modelos.Usuario;
import com.example.midliquidacion.infraestructura.DTOs.RespuestaUsuarioDTO;

@Service
public class UsuariosCrudOutImpl implements UsuariosCrudOut {

    // inicializo objeto de tipo RestClient para hacer peticiones HTTP
    private final RestClient cuentasRestClient;

    public UsuariosCrudOutImpl(@Qualifier("cuentasRestClient") RestClient cuentasRestClient) {
        this.cuentasRestClient = cuentasRestClient;
    }

    // recibe un json
    // mapeo a RespuestaUsuarioDTO usando framework Jackson
    // convierto a POJO Usuario para no contaminar el dominio con el framework Jackson

    @Override
    public Optional<Usuario> obtenerUsuario(String cedula) {
        RespuestaUsuarioDTO respuesta = cuentasRestClient.get()
                .uri("/usuarios/{cedula}", cedula)
                .retrieve()
                .body(RespuestaUsuarioDTO.class);

        if (respuesta == null || respuesta.toUsuario() == null) {
            return Optional.empty();
        }

        return Optional.of(respuesta.toUsuario());
    }
}
