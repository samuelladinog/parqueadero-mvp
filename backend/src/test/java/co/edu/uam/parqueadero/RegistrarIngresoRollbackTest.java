package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.infraestructura.lector.LectorManual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Prueba contra PostgreSQL: si falla el registro del evento, el cupo y el cobro se revierten. */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class RegistrarIngresoRollbackTest {

    @Autowired
    private RegistrarIngresoServicio servicio;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoBean
    private RepositorioEventos eventos;

    @Test
    void revierteCupoSiFallaRegistroDelEvento() {

        Long sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion) VALUES ('Sede rollback HU04', 'Prueba') RETURNING id",
                Long.class);

        try {
            Long cupoId = jdbc.queryForObject(
                    "INSERT INTO cupo (sede_id, codigo, tipo_vehiculo, estado) VALUES (?, 'C01', 'CARRO', 'DISPONIBLE') RETURNING id",
                    Long.class, sedeId);
            jdbc.update("INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor) VALUES "
                    + "(?, 'Carro diurna', 'CARRO', 'DIURNA', '06:00', '18:00', 10000), "
                    + "(?, 'Carro nocturna', 'CARRO', 'NOCTURNA', '18:00', '06:00', 8000)", sedeId, sedeId);

            when(eventos.guardar(any()))
                    .thenThrow(new IllegalStateException("Fallo simulado"));

            assertThatThrownBy(() ->
                    servicio.registrar(sedeId, new LectorManual("ABC123")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Fallo simulado");

            verify(eventos).guardar(any());

            String estado = jdbc.queryForObject(
                    "SELECT estado FROM cupo WHERE id = ?",
                    String.class, cupoId);

            assertThat(estado).isEqualTo("DISPONIBLE");
            Integer cobros = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM cobro WHERE sede_id = ?", Integer.class, sedeId);
            assertThat(cobros).as("el cobro también se revierte").isZero();

        } finally {
            jdbc.update("DELETE FROM evento_acceso WHERE sede_id = ?", sedeId);
            jdbc.update("DELETE FROM cobro WHERE sede_id = ?", sedeId);
            jdbc.update("DELETE FROM tarifa WHERE sede_id = ?", sedeId);
            jdbc.update("DELETE FROM cupo WHERE sede_id = ?", sedeId);
            jdbc.update("DELETE FROM sede WHERE id = ?", sedeId);
        }
    }
}
