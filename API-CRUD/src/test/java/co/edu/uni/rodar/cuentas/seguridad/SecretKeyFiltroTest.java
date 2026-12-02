package co.edu.uni.rodar.cuentas.seguridad;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecretKeyFiltroTest {

    @Test
    void noPermiteIniciarSinUnSecretoConfigurado() {
        assertThatThrownBy(() -> new SecretKeyFiltro(" "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must be configured");
    }

    @Test
    void aceptaElSecretoConfiguradoEnElHeader() throws Exception {
        SecretKeyFiltro filtro = new SecretKeyFiltro("configured-secret");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/usuarios");
        request.addHeader(SecretKeyFiltro.SECRET_KEY_HEADER, "configured-secret");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filtro.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }
}
