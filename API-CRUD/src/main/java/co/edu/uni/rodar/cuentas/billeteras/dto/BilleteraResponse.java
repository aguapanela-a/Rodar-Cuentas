package co.edu.uni.rodar.cuentas.billeteras.dto;

import co.edu.uni.rodar.cuentas.billeteras.models.Billetera;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Respuesta de GET /usuarios/{id}/billetera. */
public record BilleteraResponse(
        String cedula,
        long saldo,
        String moneda,
        @JsonProperty("liquidacion_pendiente") boolean liquidacionPendiente
) {

    public static BilleteraResponse desde(Billetera billetera, boolean liquidacionPendiente) {
        return new BilleteraResponse(billetera.getUsuario().getCedula(), billetera.getSaldo(), "COP",
                liquidacionPendiente);
    }
}
