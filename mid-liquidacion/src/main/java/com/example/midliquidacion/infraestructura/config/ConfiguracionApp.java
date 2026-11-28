package com.example.midliquidacion.infraestructura.config;

import com.example.midliquidacion.aplicacion.casosUso.CrearMovimientoImpl;
import com.example.midliquidacion.aplicacion.casosUso.RecargarSaldoImpl;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.CrearMovimientoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.RecargarSaldoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.CrearMovimientoOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.PasarelaPagosOut;
import com.example.midliquidacion.aplicacion.puertos.puertos_salida.UsuariosCrudOut;
import com.example.midliquidacion.dominio.servicios.VerificarRecarga;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ConfiguracionApp {
    @Value("${servicios.cuentas.crud.url}")
    private String url;


    // las clases del dominio que NO pueden ser inicializadas directamente por spring se inician aqui manualmente
    @Bean
    public VerificarRecarga verificarRecarga() {
        return new VerificarRecarga();
    }

    @Bean
    public CrearMovimientoIn crearMovimientoIn(CrearMovimientoOut crearMovimientoOut) {
        return new CrearMovimientoImpl(crearMovimientoOut);
    }

    @Bean
    public RecargarSaldoIn recargarSaldoIn(VerificarRecarga verificarRecarga, UsuariosCrudOut usuariosCrud,
                                          PasarelaPagosOut pasarelaPagos) {
        return new RecargarSaldoImpl(verificarRecarga, usuariosCrud, pasarelaPagos);
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder
                .baseUrl(url)
                .build();
    }
}