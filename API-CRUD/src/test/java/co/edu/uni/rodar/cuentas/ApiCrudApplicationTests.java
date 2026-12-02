package co.edu.uni.rodar.cuentas;

import co.edu.uni.rodar.cuentas.seguridad.SecretKeyFiltro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "API_SECRET_KEY=test-gateway-secret",
        "DB_POOL_MAX=5"
})
@AutoConfigureMockMvc
@Testcontainers
class ApiCrudApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    private MockMvc mvc;

    @Test
    void contextLoads() {
    }

    @Test
    void healthRespondeConElEstadoYNombreDelServicio() throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ok"))
                .andExpect(jsonPath("$.servicio").value("cuentas-crud"));

        mvc.perform(post("/health"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rutasProtegidasRechazanLaClaveAusenteOIncorrectaYAceptanLaCorrecta() throws Exception {
        mvc.perform(get("/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("acceso_no_autorizado"));

        mvc.perform(get("/usuarios").header(SecretKeyFiltro.SECRET_KEY_HEADER, "clave-incorrecta"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("acceso_no_autorizado"));

        mvc.perform(get("/usuarios").header(SecretKeyFiltro.SECRET_KEY_HEADER, "test-gateway-secret"))
                .andExpect(status().isOk());
    }

}
