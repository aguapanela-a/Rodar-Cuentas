package co.edu.uni.rodar.cuentas.integracion;

import co.edu.uni.rodar.cuentas.seguridad.SecretKeyFiltro;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@TestConfiguration(proxyBeanMethods = false)
class IntegracionMockMvcConfiguration {

    @Bean
    MockMvcBuilderCustomizer gatewaySecretHeader() {
        return builder -> builder.defaultRequest(
                MockMvcRequestBuilders.get("/")
                        .header(SecretKeyFiltro.SECRET_KEY_HEADER, "test-gateway-secret"));
    }
}
