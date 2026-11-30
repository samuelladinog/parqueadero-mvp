package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.ConsultarEventosServicio;
import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas contra PostgreSQL de HU-10: filtros de la consulta de eventos. */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class ConsultaEventosIntegracionTest {

    @Autowired
    private ConsultarEventosServicio servicio;

    @Autowired
    private JdbcTemplate jdbc;

    private Long sedeId;
    private String placa;
    private String otraPlaca;

    private final LocalDate fecha = LocalDate.of(2099, 11, 29);

    @BeforeEach
    void preparar() {
        sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion) VALUES ('Sede HU10', 'Calle prueba') RETURNING id",
                Long.class);

        String sufijo = UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();

        placa = "ABC" + sufijo;
        otraPlaca = "XYZ" + sufijo;

        insertar(placa, "INGRESO", fecha.atTime(8, 0));
        insertar(placa, "SALIDA", fecha.atTime(10, 0));
        insertar(otraPlaca, "INGRESO", fecha.atTime(9, 0));
        insertar(placa, "INGRESO", fecha.minusDays(1).atTime(8, 0));
    }

    private void insertar(String placa, String tipo, LocalDateTime hora) {
        jdbc.update("""
                INSERT INTO evento_acceso
                (sede_id, placa, tipo_vehiculo, tipo, confianza,
                 lectura_manual, acceso_autorizado, fecha_hora)
                VALUES (?, ?, 'CARRO', ?, 95, false, true, ?)
                """, sedeId, placa, tipo, hora);
    }

    @Test
    void filtraPorPlaca() {
        assertThat(servicio.consultar(placa, null))
                .hasSize(3)
                .allMatch(evento -> evento.placa().equals(placa));
    }

    @Test
    void filtraPorFecha() {
        assertThat(servicio.consultar(null, fecha))
                .filteredOn(evento -> evento.sedeId().equals(sedeId))
                .hasSize(3)
                .allMatch(evento -> evento.fechaHora().toLocalDate().equals(fecha));
    }

    @Test
    void combinaPlacaYFecha() {
        assertThat(servicio.consultar(placa, fecha))
                .hasSize(2)
                .extracting(EventoConsulta::tipo)
                .containsExactly("SALIDA", "INGRESO");
    }

    @Test
    void devuelveListaVacia() {
        assertThat(servicio.consultar(placa, fecha.plusDays(1)))
                .isEmpty();
    }
}
