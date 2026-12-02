package com.example.midliquidacion;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.RecargarSaldoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.LiquidarViajeIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.PasarelaPagosOut;
import com.example.midliquidacion.dominio.excepciones.BusinessException;
import com.example.midliquidacion.dominio.servicios.VerificarRecarga;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "stripe.secretkey=sk_test_ficticia",
        "stripe.checkout.success-url=https://example.com/exito",
        "stripe.checkout.cancel-url=https://example.com/cancelacion",
        "stripe.webhook.secret=whsec_test_ficticia",
        "api.cuentas.url=http://localhost:8080",
        "api.viajes.gateway=http://localhost:8081"
})
class MidLiquidacionApplicationTests {

    @Autowired
    private ApplicationContext contexto;

    @Test
    void contextLoads() {
        assertEquals(1, contexto.getBeansOfType(VerificarRecarga.class).size());
        assertEquals(1, contexto.getBeansOfType(RecargarSaldoIn.class).size());
        assertEquals(1, contexto.getBeansOfType(ConsultaCRUDCuentasOut.class).size());
        assertEquals(1, contexto.getBeansOfType(PasarelaPagosOut.class).size());
        assertEquals(1, contexto.getBeansOfType(CrearMovimientoOut.class).size());
        assertEquals(1, contexto.getBeansOfType(LiquidarViajeIn.class).size());
        assertEquals(1, contexto.getBeansOfType(TotalViajesCuentasIn.class).size());

        assertThrows(BusinessException.class,
                () -> contexto.getBean(RecargarSaldoIn.class).recargarSaldo("123456789", BigDecimal.ZERO));
    }
}