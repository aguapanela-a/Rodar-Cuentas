package com.example.midliquidacion.infraestructura.DTOs;

import com.example.midliquidacion.dominio.modelos.Usuario;

public record RespuestaUsuarioDTO(String cedula, String nombreCompleto) {

    public Usuario toUsuario() {
        return new Usuario(cedula, nombreCompleto);
    }
}
