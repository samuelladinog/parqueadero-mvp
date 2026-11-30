package co.edu.uam.parqueadero;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** La documentación de la API (Swagger) se genera con la aplicación completa y se puede leer sin sesión. */
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class DocumentacionApiIntegracionTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void laDocumentacionOpenApiListaLosEndpointsSinPedirUsuario() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Parqueadero MVP – API"))
                .andExpect(jsonPath("$.paths['/api/sedes/{sedeId}/ingresos/camara']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.httpBasic.scheme").value("basic"));
    }

    @Test
    void swaggerUiEstaDisponibleSinSesion() throws Exception {
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
