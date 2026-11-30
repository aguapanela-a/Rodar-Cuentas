package co.edu.uni.rodar.cuentas.liquidaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /usuarios/{usuarioId}/liquidaciones: { "referencia": "<id del viaje>" }. */
public record CrearLiquidacionRequest(

        @NotBlank(message = "La referencia es obligatoria")
        @Size(max = 100, message = "La referencia admite máximo 100 caracteres")
        String referencia
) {
}
