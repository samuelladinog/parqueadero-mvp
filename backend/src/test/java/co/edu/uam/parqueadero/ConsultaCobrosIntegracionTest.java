package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobrosServicio;
import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas contra PostgreSQL de HU-10: filtros de la consulta de cobros. */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class ConsultaCobrosIntegracionTest {

    @Autowired
    private ConsultarCobrosServicio servicio;

    @Autowired
    private JdbcTemplate jdbc;

    private Long sedeId;
    private Long tarifaId;
    private String placa;
    private String otraPlaca;

    private final LocalDate fecha = LocalDate.of(2099, 11, 29);

    @BeforeEach
    void preparar() {
        sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion) VALUES ('Sede HU10', 'Calle prueba') RETURNING id",
                Long.class);

        tarifaId = jdbc.queryForObject("""
                INSERT INTO tarifa
                (sede_id, nombre, tipo_vehiculo, franja,
                 hora_inicio, hora_fin, valor)
                VALUES (?, 'Tarifa prueba', 'CARRO', 'DIURNA',
                        '06:00', '18:00', 5000)
                RETURNING id
                """, Long.class, sedeId);

        String sufijo = UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();

        placa = "ABC" + sufijo;
        otraPlaca = "XYZ" + sufijo;

        insertar(placa, fecha, "PENDIENTE");
        insertar(placa, fecha.minusDays(1), "PAGADO");
        insertar(otraPlaca, fecha, "PAGADO");
    }

    private void insertar(String placa, LocalDate dia, String estado) {
        jdbc.update("""
                INSERT INTO cobro
                (placa, sede_id, tarifa_id, dia_operativo, valor, estado)
                VALUES (?, ?, ?, ?, 5000, ?)
                """, placa, sedeId, tarifaId, dia, estado);
    }

    @Test
    void filtraPorPlaca() {
        assertThat(servicio.consultar(placa, null, null))
                .hasSize(2)
                .allMatch(cobro -> cobro.placa().equals(placa));
    }

    @Test
    void filtraPorFecha() {
        assertThat(servicio.consultar(null, fecha, null))
                .filteredOn(cobro -> cobro.sedeId().equals(sedeId))
                .hasSize(2)
                .allMatch(cobro -> cobro.diaOperativo().equals(fecha));
    }

    @Test
    void filtraPendientes() {
        assertThat(servicio.consultar(null, null, "PENDIENTE"))
                .filteredOn(cobro -> cobro.sedeId().equals(sedeId))
                .hasSize(1)
                .extracting(CobroConsulta::estado)
                .containsExactly("PENDIENTE");
    }

    @Test
    void filtraPagados() {
        assertThat(servicio.consultar(null, null, "PAGADO"))
                .filteredOn(cobro -> cobro.sedeId().equals(sedeId))
                .hasSize(2)
                .allMatch(cobro -> cobro.estado().equals("PAGADO"));
    }

    @Test
    void combinaLosTresFiltros() {
        assertThat(servicio.consultar(placa, fecha, "PENDIENTE"))
                .hasSize(1)
                .allMatch(cobro -> cobro.placa().equals(placa)
                        && cobro.diaOperativo().equals(fecha)
                        && cobro.estado().equals("PENDIENTE"));
    }

    @Test
    void devuelveListaVacia() {
        assertThat(servicio.consultar(placa, fecha, "PAGADO"))
                .isEmpty();
    }
}
