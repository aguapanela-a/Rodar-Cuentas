package com.example.midliquidacion.infraestructura.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestClientConfigTest {

    private static final String BASE_URL = "http://service.test";
    private static final String SECRET_KEY = "test-gateway-secret";

    private final RestClientConfig config = new RestClientConfig();

    @Test
    void agregaSecretoGatewayAlConsultarCuentas() {
        verificarHeader(config.cuentasRestClient(BASE_URL, SECRET_KEY));
    }

    @Test
    void agregaSecretoGatewayAlConsultarViajes() {
        verificarHeader(config.viajesRestClient(BASE_URL, SECRET_KEY));
    }

    private void verificarHeader(RestClient clienteConfigurado) {
        RestClient.Builder builder = clienteConfigurado.mutate();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();

        servidor.expect(requestTo(BASE_URL + "/probe"))
                .andExpect(header(SecretKeyFiltro.SECRET_KEY_HEADER, SECRET_KEY))
                .andRespond(withSuccess());

        builder.build().get().uri("/probe").retrieve().toBodilessEntity();

        servidor.verify();
    }
}
