package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.dominio.excepciones.VehiculoYaIngresadoException;
import co.edu.uam.parqueadero.infraestructura.lector.LectorManual;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba contra PostgreSQL de HU-04 y HU-09: dos lecturas simultáneas de la misma moto registran un solo ingreso
 * y ocupan un solo cupo; la otra lectura se rechaza porque el vehículo ya está dentro.
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class IngresoConcurrenciaTest {

    @Autowired
    private RegistrarIngresoServicio ingreso;

    @Autowired
    private JdbcTemplate jdbc;

    private Long sedeId;

    @BeforeEach
    void prepararSede() {
        sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion) VALUES ('Sede concurrencia ingresos', 'Prueba') RETURNING id",
                Long.class);
        jdbc.update("INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor) VALUES "
                + "(?, 'Moto diurna', 'MOTO', 'DIURNA', '06:00', '18:00', 0), "
                + "(?, 'Moto nocturna', 'MOTO', 'NOCTURNA', '18:00', '06:00', 0)", sedeId, sedeId);
        jdbc.update("INSERT INTO cupo (sede_id, codigo, tipo_vehiculo, estado) VALUES "
                + "(?, 'M-01', 'MOTO', 'DISPONIBLE'), (?, 'M-02', 'MOTO', 'DISPONIBLE')", sedeId, sedeId);
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM evento_acceso WHERE sede_id = ?", sedeId);
        jdbc.update("DELETE FROM cupo WHERE sede_id = ?", sedeId);
        jdbc.update("DELETE FROM tarifa WHERE sede_id = ?", sedeId);
        jdbc.update("DELETE FROM sede WHERE id = ?", sedeId);
    }

    @Test
    void dosIngresosSimultaneosDeLaMismaMotoOcupanUnSoloCupo() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<?>> lecturas = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            lecturas.add(hilos.submit(() -> {
                salida.await();
                return ingreso.registrar(sedeId, new LectorManual("XYZ98B"));
            }));
        }

        salida.countDown();
        int registrados = 0;
        int rechazados = 0;
        for (Future<?> lectura : lecturas) {
            try {
                lectura.get();
                registrados++;
            } catch (ExecutionException e) {
                assertThat(e.getCause()).isInstanceOf(VehiculoYaIngresadoException.class);
                rechazados++;
            }
        }
        hilos.shutdown();

        assertThat(registrados).isEqualTo(1);
        assertThat(rechazados).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM cupo WHERE sede_id = ? AND estado = 'OCUPADO'",
                Integer.class, sedeId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM evento_acceso WHERE sede_id = ? AND tipo = 'INGRESO'",
                Integer.class, sedeId)).isEqualTo(1);
    }
}
