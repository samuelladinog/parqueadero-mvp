package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba contra PostgreSQL de HU-08: seis pagos simultáneos del mismo cobro con la misma clave terminan en un
 * solo pago; uno es nuevo y los demás reciben ese mismo pago, sin errores.
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class PagoConcurrenciaTest {

    private static final int SOLICITUDES = 6;

    @Autowired
    private RegistrarPagoServicio caja;

    @Autowired
    private JdbcTemplate jdbc;

    private Long sedeId;
    private Long cobroId;

    @BeforeEach
    void prepararCobro() {
        sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion) VALUES ('Sede concurrencia pagos', 'Prueba') RETURNING id",
                Long.class);
        Long tarifaId = jdbc.queryForObject(
                "INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor) "
                        + "VALUES (?, 'Carro diurna', 'CARRO', 'DIURNA', '06:00', '18:00', 10000) RETURNING id",
                Long.class, sedeId);
        cobroId = jdbc.queryForObject(
                "INSERT INTO cobro (placa, sede_id, tarifa_id, dia_operativo, valor, estado, fecha_creacion) "
                        + "VALUES ('CON123', ?, ?, CURRENT_DATE, 10000, 'PENDIENTE', CURRENT_TIMESTAMP) RETURNING id",
                Long.class, sedeId, tarifaId);
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM pago WHERE cobro_id IN (SELECT id FROM cobro WHERE sede_id = ?)", sedeId);
        jdbc.update("DELETE FROM cobro WHERE sede_id = ?", sedeId);
        jdbc.update("DELETE FROM tarifa WHERE sede_id = ?", sedeId);
        jdbc.update("DELETE FROM sede WHERE id = ?", sedeId);
    }

    @Test
    void seisPagosSimultaneosConLaMismaClaveDejanUnSoloPagoSinErrores() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(SOLICITUDES);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<RegistrarPagoServicio.Resultado>> respuestas = new ArrayList<>();
        Callable<RegistrarPagoServicio.Resultado> pagar = () -> {
            salida.await();
            return caja.pagarEnEfectivo(sedeId, cobroId, "caja-concurrencia-1");
        };
        for (int i = 0; i < SOLICITUDES; i++) {
            respuestas.add(hilos.submit(pagar));
        }

        salida.countDown();
        List<RegistrarPagoServicio.Resultado> resultados = new ArrayList<>();
        for (Future<RegistrarPagoServicio.Resultado> respuesta : respuestas) {
            resultados.add(respuesta.get());
        }
        hilos.shutdown();

        assertThat(resultados).filteredOn(RegistrarPagoServicio.Resultado::nuevo).hasSize(1);
        assertThat(resultados).extracting(r -> r.pago().id()).containsOnly(resultados.getFirst().pago().id());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM pago WHERE cobro_id = ?", Integer.class, cobroId))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT estado FROM cobro WHERE id = ?", String.class, cobroId))
                .isEqualTo("PAGADO");
    }
}
