package co.edu.uam.parqueadero.infraestructura.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación automática de la API (Swagger UI en {@code /swagger-ui.html}, JSON en {@code /v3/api-docs}).
 * Declara HTTP Basic para que el botón "Authorize" permita probar los endpoints con un usuario real.
 */
@Configuration
public class ConfiguracionOpenApi {

    private static final String ESQUEMA = "httpBasic";

    @Bean
    public OpenAPI documentacionApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Parqueadero MVP – API")
                        .version("1.0.0")
                        .description("Ingreso y salida de vehículos por placa, cupos, tarifas, cobros y pagos. "
                                + "Los errores se responden con ProblemDetail (RFC 9457). Usuarios de prueba: "
                                + "admin@parqueadero.local (ADMIN) y operador@parqueadero.local (OPERADOR)."))
                .components(new Components().addSecuritySchemes(ESQUEMA,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
