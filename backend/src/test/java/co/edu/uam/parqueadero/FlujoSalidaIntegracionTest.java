package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobroServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarSalidaServicio;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.LectorManual;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Escenarios de la demo contra PostgreSQL: el carro entra, intenta salir sin pagar (no abre), paga,
 * sale (abre, libera el cupo) y vuelve a entrar sin cobro nuevo ocupando otra vez el cupo.
 */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class FlujoSalidaIntegracionTest {

    @Autowired
    private RegistrarIngresoServicio ingreso;

    @Autowired
    private ConsultarCobroServicio consultarCobro;

    @Autowired
    private RegistrarPagoServicio caja;

    @Autowired
    private RegistrarSalidaServicio salida;

    @Autowired
    private JdbcTemplate jdbc;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void entraIntentaSalirSinPagarPagaSaleYReingresaSinCobroNuevo() {
        Long sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion, umbral_confianza) VALUES ('Sede salida', 'Calle 3', 85.00) RETURNING id",
                Long.class);
        jdbc.update("INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor) VALUES "
                + "(?, 'Carro diurna', 'CARRO', 'DIURNA', '06:00', '18:00', 10000), "
                + "(?, 'Carro nocturna', 'CARRO', 'NOCTURNA', '18:00', '06:00', 8000)", sedeId, sedeId);
        // Un solo cupo: si la salida no lo liberara, el reingreso fallaría con LLENO.
        Long cupoId = jdbc.queryForObject("INSERT INTO cupo (sede_id, codigo, tipo_vehiculo, estado) "
                + "VALUES (?, 'C01', 'CARRO', 'DISPONIBLE') RETURNING id", Long.class, sedeId);
        var camara = new AdaptadorCamaraLpr(new ResultadoCamaraLpr("SAL123", 0.95));

        ingreso.registrar(sedeId, camara);
        var sinPagar = salida.registrar(sedeId, camara);
        caja.pagarEnEfectivo(sedeId, consultarCobro.delDia(sedeId, "SAL123").orElseThrow().id(), null);
        var pagado = salida.registrar(sedeId, new LectorManual("SAL123"));
        entityManager.flush();
        String cupoTrasSalir = jdbc.queryForObject("SELECT estado FROM cupo WHERE id = ?", String.class, cupoId);
        ingreso.registrar(sedeId, camara);
        entityManager.flush();

        assertThat(sinPagar.decision().abre()).isFalse();
        assertThat(pagado.decision().abre()).isTrue();
        assertThat(pagado.salida()).hasValueSatisfying(e -> assertThat(e.cupoId()).isEqualTo(cupoId));
        assertThat(cupoTrasSalir).isEqualTo("DISPONIBLE");
        assertThat(jdbc.queryForObject("SELECT estado FROM cupo WHERE id = ?", String.class, cupoId))
                .isEqualTo("OCUPADO");
        Integer cobros = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cobro WHERE placa = 'SAL123' AND sede_id = ?", Integer.class, sedeId);
        Integer salidas = jdbc.queryForObject(
                "SELECT COUNT(*) FROM evento_acceso WHERE placa = 'SAL123' AND sede_id = ? AND tipo = 'SALIDA'",
                Integer.class, sedeId);
        assertThat(cobros).isEqualTo(1);
        assertThat(salidas).isEqualTo(1);
    }
}
