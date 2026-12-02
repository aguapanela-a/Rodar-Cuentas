package com.example.midliquidacion.aplicacion.casosUso;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.RecargarSaldoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.PasarelaPagosOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.dominio.excepciones.BusinessException;
import com.example.midliquidacion.dominio.modelos.ResultadoPago;
import com.example.midliquidacion.dominio.servicios.VerificarRecarga;
import java.math.BigDecimal;

public class RecargarSaldoImpl implements RecargarSaldoIn {
    private final VerificarRecarga verificarRecarga;
    private final ConsultaCRUDCuentasOut usuariosCrud;
    private final PasarelaPagosOut pasarelaPagos;
    public RecargarSaldoImpl(VerificarRecarga verificarRecarga, ConsultaCRUDCuentasOut usuariosCrud,
                             PasarelaPagosOut pasarelaPagos) {
        this.verificarRecarga = verificarRecarga;
        this.usuariosCrud = usuariosCrud;
        this.pasarelaPagos = pasarelaPagos;
    }


    // finalmente retorna la url de la pasarela de pagos para que el front redirija al usuario
    @Override
    public String recargarSaldo(String cedula, BigDecimal valor) {
        // llama nucleo para que verifique el valor de la recarga
        verificarRecarga.verificar(valor);

        // llama a puerto de salida de ususarios para verificar existencia
        usuariosCrud.obtenerUsuario(cedula)
                .orElseThrow(() -> new BusinessException("usuario_no_encontrado", "El usuario no existe"));

        // llama a puerto de salida de pagos para generar el enlace de pago
        ResultadoPago resultado = pasarelaPagos.procesarPago(cedula, valor);
        if (resultado == null || !resultado.isExitoso() || resultado.getUrl() == null || resultado.getUrl().isBlank()) {
            throw new BusinessException("pago_rechazado", "La pasarela de pagos rechazó la transacción");
        }
        return resultado.getUrl();
    }
}
