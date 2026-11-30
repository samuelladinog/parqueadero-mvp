package co.edu.uam.parqueadero.infraestructura.seguridad;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobrosServicio;
import co.edu.uam.parqueadero.infraestructura.persistencia.UsuarioEntidad;
import co.edu.uam.parqueadero.web.ConsultaCobrosControlador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de seguridad de HU-10: solo el administrador consulta cobros. */
@WebMvcTest(controllers = ConsultaCobrosControlador.class)
@Import(ConfiguracionSeguridad.class)
class ConsultaCobrosSeguridadTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UsuarioDetailsService servicioUsuarios;

    @MockitoBean
    private ConsultarCobrosServicio servicio;

    @BeforeEach
    void preparar() {
        when(servicioUsuarios.loadUserByUsername("admin@ejemplo.test"))
                .thenReturn(new UsuarioPrincipal(new UsuarioEntidad(
                        "Admin", "admin@ejemplo.test",
                        passwordEncoder.encode("clave-admin"),
                        "ADMIN", true)));

        when(servicioUsuarios.loadUserByUsername("operador@ejemplo.test"))
                .thenReturn(new UsuarioPrincipal(new UsuarioEntidad(
                        "Operador", "operador@ejemplo.test",
                        passwordEncoder.encode("clave-operador"),
                        "OPERADOR", true)));
    }

    @Test
    void administradorPuedeConsultar() throws Exception {
        when(servicio.consultar(null, null, null)).thenReturn(List.of());

        mvc.perform(get("/api/admin/cobros")
                .with(httpBasic("admin@ejemplo.test", "clave-admin")))
                .andExpect(status().isOk());
    }

    @Test
    void operadorNoPuedeConsultar() throws Exception {
        mvc.perform(get("/api/admin/cobros")
                .with(httpBasic("operador@ejemplo.test", "clave-operador")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(servicio);
    }

    @Test
    void sinCredencialesDevuelve401() throws Exception {
        mvc.perform(get("/api/admin/cobros"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(servicio);
    }

    @Test
    void sinRegistrosDevuelve200() throws Exception {
        when(servicio.consultar("ZZZ999", null, null))
                .thenReturn(List.of());

        mvc.perform(get("/api/admin/cobros")
                .param("placa", "ZZZ999")
                .with(httpBasic("admin@ejemplo.test", "clave-admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Sin registros"))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.registros").isEmpty());
    }

    @Test
    void recibeLosTresFiltros() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 11, 29);

        when(servicio.consultar("ABC123", fecha, "PAGADO"))
                .thenReturn(List.of());

        mvc.perform(get("/api/admin/cobros")
                .param("placa", "ABC123")
                .param("fecha", "2026-11-29")
                .param("estado", "PAGADO")
                .with(httpBasic("admin@ejemplo.test", "clave-admin")))
                .andExpect(status().isOk());

        verify(servicio).consultar("ABC123", fecha, "PAGADO");
    }
}
