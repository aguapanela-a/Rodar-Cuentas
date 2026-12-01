package com.example.midliquidacion.infraestructura.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("cuentasRestClient")
    public RestClient cuentasRestClient(
        RestClient.Builder builder,
        @Value("${api.cuentas.url}") String url
    ) {
        return builder
            .baseUrl(url)
            .build();
    }

    @Bean("viajesRestClient")
    public RestClient viajesRestClient(
        RestClient.Builder builder,
        @Value("${api.viajes.gateway}") String url
    ) {
        return builder
            .baseUrl(url)
            .build();   
}