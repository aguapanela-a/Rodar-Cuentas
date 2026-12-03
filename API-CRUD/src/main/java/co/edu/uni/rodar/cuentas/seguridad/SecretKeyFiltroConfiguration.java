package co.edu.uni.rodar.cuentas.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class SecretKeyFiltroConfiguration {

    @Bean
    FilterRegistrationBean<SecretKeyFiltro> secretKeyFiltroRegistration(
            @Value("${api.secret.key}") String apiSecretKey) {
        FilterRegistrationBean<SecretKeyFiltro> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SecretKeyFiltro(apiSecretKey));
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
