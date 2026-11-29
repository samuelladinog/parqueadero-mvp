package co.edu.uam.parqueadero;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica que la migración V2 deje la base lista para la demo: sede, usuarios con BCrypt,
 * tarifas que cumplen RN-01 y RN-02, y cupos por tipo. Corre en el CI contra PostgreSQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class DatosInicialesIntegracionTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MockMvc mvc;

    @Test
    void creaLaSedePrincipalConUmbral85() {
        BigDecimal umbral = jdbc.queryForObject(
                "SELECT umbral_confianza FROM sede WHERE nombre = 'Sede Principal'", BigDecimal.class);
        assertThat(umbral).isEqualByComparingTo("85.00");
    }

    @Test
    void creaLosUsuariosDePruebaConContrasenasBCrypt() {
        var encoder = new BCryptPasswordEncoder();
        String hashAdmin = jdbc.queryForObject(
                "SELECT password_hash FROM usuario WHERE correo = 'admin@parqueadero.local' AND rol = 'ADMIN'",
                String.class);
        String hashOperador = jdbc.queryForObject(
                "SELECT password_hash FROM usuario WHERE correo = 'operador@parqueadero.local' AND rol = 'OPERADOR'",
                String.class);

        assertThat(encoder.matches("Admin2026*", hashAdmin)).isTrue();
        assertThat(encoder.matches("Operador2026*", hashOperador)).isTrue();
    }

    @Test
    void lasTarifasCumplenRn01YRn02() {
        BigDecimal carroDiurna = tarifa("CARRO", "DIURNA");
        BigDecimal carroNocturna = tarifa("CARRO", "NOCTURNA");

        assertThat(carroNocturna).isLessThan(carroDiurna);
        assertThat(tarifa("MOTO", "DIURNA")).isZero();
        assertThat(tarifa("MOTO", "NOCTURNA")).isZero();
    }

    @Test
    void creaCincoCuposDeCarroYDosDeMotoDisponibles() {
        assertThat(cuposDisponibles("CARRO")).isEqualTo(5);
        assertThat(cuposDisponibles("MOTO")).isEqualTo(2);
    }

    @Test
    void elAdministradorIniciaSesionConSuUsuarioReal() throws Exception {
        mvc.perform(get("/api/auth/yo").with(httpBasic("admin@parqueadero.local", "Admin2026*")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void elOperadorNoPuedeEntrarALaAdministracion() throws Exception {
        mvc.perform(get("/api/admin/sedes/1/tarifas").with(httpBasic("operador@parqueadero.local", "Operador2026*")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unaContrasenaIncorrectaSeRechaza() throws Exception {
        mvc.perform(get("/api/auth/yo").with(httpBasic("admin@parqueadero.local", "otra-clave")))
                .andExpect(status().isUnauthorized());
    }

    private BigDecimal tarifa(String tipo, String franja) {
        return jdbc.queryForObject(
                "SELECT t.valor FROM tarifa t JOIN sede s ON s.id = t.sede_id "
                        + "WHERE s.nombre = 'Sede Principal' AND t.tipo_vehiculo = ? AND t.franja = ? AND t.activa",
                BigDecimal.class, tipo, franja);
    }

    private Integer cuposDisponibles(String tipo) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM cupo c JOIN sede s ON s.id = c.sede_id "
                        + "WHERE s.nombre = 'Sede Principal' AND c.tipo_vehiculo = ? AND c.estado = 'DISPONIBLE'",
                Integer.class, tipo);
    }
}
