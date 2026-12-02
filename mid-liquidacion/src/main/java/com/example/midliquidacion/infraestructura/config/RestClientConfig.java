package com.example.midliquidacion.infraestructura.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("cuentasRestClient")
    public RestClient cuentasRestClient(
        @Value("${api.cuentas.url}") String url,
        @Value("${api.secret.key}") String secretKey
    ) {
        return RestClient.builder()
            .baseUrl(url)
            .defaultHeader(SecretKeyFiltro.SECRET_KEY_HEADER, secretKey)
            .build();
    }

    @Bean("viajesRestClient")
    public RestClient viajesRestClient(
        @Value("${api.viajes.gateway}") String url,
        @Value("${api.secret.key}") String secretKey
    ) {
        return RestClient.builder()
            .baseUrl(url)
            .defaultHeader(SecretKeyFiltro.SECRET_KEY_HEADER, secretKey)
            .build();   
    }
}