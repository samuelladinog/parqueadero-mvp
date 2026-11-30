package co.edu.uam.parqueadero.infraestructura.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/** HTTP Basic sin sesion: ADMIN administra; OPERADOR y ADMIN registran ingresos. */
@Configuration
public class ConfiguracionSeguridad {

    /** Crea la configuración; Spring la instancia al arrancar. */
    public ConfiguracionSeguridad() {
    }

    /** {@return cifrador BCrypt para las contraseñas} */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Autentica contra los usuarios de la base de datos.
     *
     * @param servicioUsuarios servicio que carga el usuario por correo
     * @param codificador cifrador de contraseñas
     * @return el proveedor de autenticación
     */
    @Bean
    public AuthenticationProvider proveedorAutenticacion(
            UsuarioDetailsService servicioUsuarios, PasswordEncoder codificador) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(servicioUsuarios);
        proveedor.setPasswordEncoder(codificador);
        return proveedor;
    }

    /**
     * Reglas de acceso: HTTP Basic sin sesión, rutas de administración solo para ADMIN, ingresos para
     * OPERADOR y ADMIN, salud y documentación públicas. Los 401 y 403 responden con ProblemDetail.
     *
     * @param http configuración de seguridad HTTP
     * @param proveedorAutenticacion proveedor que valida usuario y contraseña
     * @param json serializador para los errores
     * @return la cadena de filtros
     * @throws Exception si la configuración falla
     */
    @Bean
    public SecurityFilterChain filtroSeguridad(
            HttpSecurity http, AuthenticationProvider proveedorAutenticacion, ObjectMapper json) throws Exception {
        return http
                .authenticationProvider(proveedorAutenticacion)
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        // Documentación de la API: se puede leer sin sesión; probar un endpoint sigue pidiendo usuario
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**")
                            .permitAll()
                        .requestMatchers("/api/admin", "/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/sedes/*/ingresos", "/api/sedes/*/ingresos/**")
                            .hasAnyRole("OPERADOR", "ADMIN")
                        .requestMatchers("/api/auth/yo").authenticated()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((peticion, respuesta, excepcion) ->
                                respuestaProblema(peticion, respuesta, HttpStatus.UNAUTHORIZED, "No autenticado", "Credenciales invalidas o ausentes", json))
                        .accessDeniedHandler((peticion, respuesta, excepcion) ->
                                respuestaProblema(peticion, respuesta, HttpStatus.FORBIDDEN, "Acceso denegado", "No tiene permisos para acceder a este recurso", json))
                )
                .httpBasic(basic -> basic.authenticationEntryPoint((peticion, respuesta, excepcion) ->
                        respuestaProblema(peticion, respuesta, HttpStatus.UNAUTHORIZED, "No autenticado", "Credenciales invalidas o ausentes", json)))
                .build();
    }

    // CORS para frontends locales durante el desarrollo. En produccion deben definirse origenes concretos.
    /** {@return orígenes, métodos y cabeceras permitidos} */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        cors.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource origenes = new UrlBasedCorsConfigurationSource();
        origenes.registerCorsConfiguration("/**", cors);
        return origenes;
    }

    /**
     * El desafío {@code WWW-Authenticate: Basic} hace que el navegador abra su propia ventana de usuario y clave.
     * Cuando la petición viene del frontend (cabecera {@code X-Requested-With: XMLHttpRequest}) se omite, para que
     * la pantalla de inicio de sesión muestre el error. Los clientes como curl o Postman siguen recibiéndolo.
     */
    private static void respuestaProblema(HttpServletRequest peticion, HttpServletResponse respuesta, HttpStatus estado,
                                        String titulo, String detalle, ObjectMapper json)
            throws IOException {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        respuesta.setStatus(estado.value());
        respuesta.setCharacterEncoding("UTF-8");
        respuesta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        if (estado == HttpStatus.UNAUTHORIZED && !"XMLHttpRequest".equals(peticion.getHeader("X-Requested-With"))) {
            respuesta.setHeader("WWW-Authenticate", "Basic realm=\"Parqueadero\"");
        }
        json.writeValue(respuesta.getOutputStream(), problema);
    }
}
