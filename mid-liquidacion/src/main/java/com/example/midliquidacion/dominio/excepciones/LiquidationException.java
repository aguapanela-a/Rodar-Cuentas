package com.example.midliquidacion.dominio.excepciones;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class LiquidationException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;
    private final String mensaje;

    public LiquidationException(
            HttpStatus status,
            String codigo,
            String mensaje
    ) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
        this.mensaje = mensaje;
    }
}