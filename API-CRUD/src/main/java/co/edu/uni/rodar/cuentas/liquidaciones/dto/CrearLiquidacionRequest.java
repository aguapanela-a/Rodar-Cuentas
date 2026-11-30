package co.edu.uni.rodar.cuentas.liquidaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /liquidaciones: { "cedula": "<cédula del usuario>", "referencia": "<id del viaje>" }. */
public record CrearLiquidacionRequest(

        @NotBlank(message = "La cédula es obligatoria")
        @Pattern(regexp = "\\d{1,20}", message = "La cédula debe tener solo dígitos (máximo 20)")
        String cedula,

        @NotBlank(message = "La referencia es obligatoria")
        @Size(max = 100, message = "La referencia admite máximo 100 caracteres")
        String referencia
) {
}
