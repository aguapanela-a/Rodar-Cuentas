package com.example.midliquidacion.infraestructura.config;

import com.example.midliquidacion.aplicacion.casosUso.CrearMovimientoImpl;
import com.example.midliquidacion.aplicacion.casosUso.LiquidarViajeImpl;
import com.example.midliquidacion.aplicacion.casosUso.RecargarSaldoImpl;
import com.example.midliquidacion.aplicacion.casosUso.TotalViajeCuentaImpl;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.LiquidarViajeIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.RecargarSaldoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaCRUDCuentasOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.ConsultaViajeZonaOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.PasarelaPagosOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.RegistrarMovimientoOut;
import com.example.midliquidacion.dominio.servicios.CalcularMinutos;
import com.example.midliquidacion.dominio.servicios.CalcularTarifa;
import com.example.midliquidacion.dominio.servicios.VerificarRecarga;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionApp {
    @Bean
    public VerificarRecarga verificarRecarga() {
        return new VerificarRecarga();
    }

    @Bean
    public CalcularMinutos calcularMinutos() {
        return new CalcularMinutos();
    }

    @Bean
    public CalcularTarifa calcularTarifa() {
        return new CalcularTarifa();
    }

    @Bean
    public CrearMovimientoIn crearMovimientoIn(CrearMovimientoOut crearMovimientoOut) {
        return new CrearMovimientoImpl(crearMovimientoOut);
    }

    @Bean
    public RecargarSaldoIn recargarSaldoIn(VerificarRecarga verificarRecarga, ConsultaCRUDCuentasOut usuariosCrud,
                                          PasarelaPagosOut pasarelaPagos) {
        return new RecargarSaldoImpl(verificarRecarga, usuariosCrud, pasarelaPagos);
    }

    @Bean
    public LiquidarViajeIn liquidarViajeIn(
            ConsultaViajeZonaOut consultaViajeZonaOut,
            RegistrarMovimientoOut registrarMovimientoOut,
            CalcularTarifa calcularTarifa,
            CalcularMinutos calcularMinutos,
            ConsultaCRUDCuentasOut consultaCRUDCuentasOut) {
        return new LiquidarViajeImpl(
                consultaViajeZonaOut,
                registrarMovimientoOut,
                calcularTarifa,
                calcularMinutos,
                consultaCRUDCuentasOut
        );
    }

    @Bean
    public TotalViajesCuentasIn totalViajesCuentasIn(
            ConsultaViajeZonaOut consultaViajeZonaOut,
            CalcularMinutos calcularMinutos,
            ConsultaCRUDCuentasOut consultaCRUDCuentasOut) {
        return new TotalViajeCuentaImpl(
                consultaViajeZonaOut,
                calcularMinutos,
                consultaCRUDCuentasOut
        );
    }
}