package com.example.midliquidacion.infraestructura.excepciones;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.example.midliquidacion.dominio.excepciones.BusinessException;
import com.example.midliquidacion.dominio.excepciones.ExcepcionesLiquidacion;
import com.example.midliquidacion.dominio.excepciones.LiquidationException;
import com.example.midliquidacion.infraestructura.DTOs.ErrorRespuestaDTO;

@RestControllerAdvice
public class ManejadorDeExcepciones {
    // respuesta de error cn el dto
    @ExceptionHandler(ExcepcionesLiquidacion.class)
    public ResponseEntity<ErrorRespuestaDTO> responderError(ExcepcionesLiquidacion ex){
        ErrorRespuestaDTO respuestaDTO = new ErrorRespuestaDTO(
                ex.getCodigo(),
                ex.getMessage(),
                ex.getDetalle()
        );
        // montos invalidos o solicitudes erroneas es 400
        // saldo insifuciente  409
        HttpStatus estado = ex.getCodigo().contains("invalido")
                ? HttpStatus.BAD_REQUEST
                : HttpStatus.CONFLICT;

        return ResponseEntity.status(estado).body(respuestaDTO);
    }

    // Errores de liquidación y resumen: cada uno trae su código HTTP
    // (404 viaje_no_encontrado, 409 saldo_insuficiente, 503 dependencia caída...).
    // Sin este manejador, Spring los respondía todos como 500.
    @ExceptionHandler(LiquidationException.class)
    public ResponseEntity<ErrorRespuestaDTO> responderErrorLiquidacion(LiquidationException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(new ErrorRespuestaDTO(ex.getCodigo(), ex.getMensaje(), Map.of()));
    }

    // Cuerpo ausente o JSON mal formado: 400, no 500.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuestaDTO> responderCuerpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErrorRespuestaDTO(
                "solicitud_invalida", "El cuerpo de la solicitud no es un JSON válido", Map.of()));
    }

    // Parámetro obligatorio ausente o con formato inválido (por ejemplo ?mes=2026-13).
    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorRespuestaDTO> responderParametroInvalido(Exception ex) {
        return ResponseEntity.badRequest().body(new ErrorRespuestaDTO(
                "parametro_invalido", "Falta un parámetro o su formato es inválido", Map.of()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorRespuestaDTO> responderErrorNegocio(BusinessException ex) {
        HttpStatus estado = switch (ex.getCodigo()) {
            case "usuario_no_encontrado" -> HttpStatus.NOT_FOUND;
            case "pago_rechazado" -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(estado).body(new ErrorRespuestaDTO(ex.getCodigo(), ex.getMessage(), null));
    }
}
