package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobroServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Flujo de punta a punta contra PostgreSQL: el carro entra, queda con cobro PENDIENTE y en la caja se paga.
 */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class PagoIntegracionTest {

    @Autowired
    private RegistrarIngresoServicio registrarIngreso;

    @Autowired
    private ConsultarCobroServicio consultarCobro;

    @Autowired
    private RegistrarPagoServicio registrarPago;

    @Autowired
    private JdbcTemplate jdbc;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void elCarroEntraYPagaUnaSolaVez() {
        Long sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion, umbral_confianza) VALUES ('Sede pago', 'Calle 2', 85.00) RETURNING id",
                Long.class);
        jdbc.update("INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor) VALUES "
                + "(?, 'Carro diurna', 'CARRO', 'DIURNA', '06:00', '18:00', 10000), "
                + "(?, 'Carro nocturna', 'CARRO', 'NOCTURNA', '18:00', '06:00', 8000)", sedeId, sedeId);
        jdbc.update("INSERT INTO cupo (sede_id, codigo, tipo_vehiculo, estado) VALUES (?, 'C01', 'CARRO', 'DISPONIBLE')",
                sedeId);

        registrarIngreso.registrar(sedeId, new AdaptadorCamaraLpr(new ResultadoCamaraLpr("PAG123", 0.95)));
        Cobro cobro = consultarCobro.delDia(sedeId, "PAG123").orElseThrow();

        var primero = registrarPago.pagarEnEfectivo(sedeId, cobro.id(), "caja-int-1");
        var repetido = registrarPago.pagarEnEfectivo(sedeId, cobro.id(), "caja-int-1");

        assertThat(primero.nuevo()).isTrue();
        assertThat(repetido.nuevo()).isFalse();
        // La prueba corre en una sola transacción: se fuerza a Hibernate a escribir el UPDATE del cobro
        // para leer con SQL lo mismo que quedaría guardado al hacer commit.
        entityManager.flush();
        Map<String, Object> fila = jdbc.queryForMap(
                "SELECT c.estado, COUNT(p.id) AS pagos, MAX(p.pase_valido_hasta) AS pase FROM cobro c "
                        + "LEFT JOIN pago p ON p.cobro_id = c.id WHERE c.id = ? GROUP BY c.estado", cobro.id());
        assertThat(fila.get("estado")).isEqualTo("PAGADO");
        assertThat(fila.get("pagos")).isEqualTo(1L);
        assertThat(fila.get("pase")).isNotNull();
    }
}
