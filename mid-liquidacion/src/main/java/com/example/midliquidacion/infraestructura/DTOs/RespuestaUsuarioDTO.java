package com.example.midliquidacion.infraestructura.DTOs;

import com.example.midliquidacion.dominio.modelos.Usuario;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RespuestaUsuarioDTO {
    private String cedula;
    private String primer_nombre;

    public RespuestaUsuarioDTO(String cedula, String primer_nombre) {
        this.cedula = cedula;
        this.primer_nombre = primer_nombre;
    }

    public Usuario toUsuario() {
        return new Usuario(cedula, primer_nombre);
    }
}