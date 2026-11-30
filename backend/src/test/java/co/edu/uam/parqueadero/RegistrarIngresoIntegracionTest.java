package co.edu.uam.parqueadero;

import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.dominio.excepciones.VehiculoYaIngresadoException;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.LectorValidadoPorOperador;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba de punta a punta contra PostgreSQL real: arranca Spring, aplica las migraciones de Flyway,
 * valida que las entidades JPA coincidan con el esquema y guarda un ingreso.
 * Cada prueba corre en una transacción que se revierte al final, así no deja datos en la base.
 * Solo corre cuando existe la variable DB_URL (el CI la define con su servicio de PostgreSQL;
 * en local se activa levantando docker compose y exportando las variables del .env).
 */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class RegistrarIngresoIntegracionTest {

    @Autowired
    private RegistrarIngresoServicio registrarIngreso;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    /** Sede de prueba con tarifas de carro para las dos franjas: el ingreso genera cobro a cualquier hora. */
    private Long crearSedeConTarifas() {
        Long sedeId = jdbc.queryForObject(
                "INSERT INTO sede (nombre, direccion, umbral_confianza) VALUES ('Sede prueba', 'Calle 1', 85.00) RETURNING id",
                Long.class);
        jdbc.update("INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor) VALUES "
                + "(?, 'Carro diurna', 'CARRO', 'DIURNA', '06:00', '18:00', 10000), "
                + "(?, 'Carro nocturna', 'CARRO', 'NOCTURNA', '18:00', '06:00', 8000)", sedeId, sedeId);
        return sedeId;
    }

    private Long crearCupoDeCarro(Long sedeId, String codigo) {
        return jdbc.queryForObject(
                "INSERT INTO cupo (sede_id, codigo, tipo_vehiculo, estado) VALUES (?, ?, 'CARRO', 'DISPONIBLE') RETURNING id",
                Long.class, sedeId, codigo);
    }

    @Test
    void elMismoCarroNoIngresaDosVecesSinSalirYConservaUnSoloCobroYUnCupo() {
        Long sedeId = crearSedeConTarifas();
        crearCupoDeCarro(sedeId, "C01");
        Long segundoCupo = crearCupoDeCarro(sedeId, "C02");
        var lectura = new AdaptadorCamaraLpr(new ResultadoCamaraLpr("XYZ789", 0.95));

        registrarIngreso.registrar(sedeId, lectura);
        assertThatThrownBy(() -> registrarIngreso.registrar(sedeId, lectura))
                .isInstanceOf(VehiculoYaIngresadoException.class);

        Map<String, Object> cobro = jdbc.queryForMap(
                "SELECT COUNT(*) AS cantidad, MIN(estado) AS estado, MIN(tarifa_id) AS tarifa FROM cobro "
                        + "WHERE placa = 'XYZ789' AND sede_id = ?", sedeId);
        assertThat(cobro.get("cantidad")).isEqualTo(1L);
        assertThat(cobro.get("estado")).isEqualTo("PENDIENTE");
        assertThat(cobro.get("tarifa")).isNotNull();
        Integer eventos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM evento_acceso WHERE placa = 'XYZ789' AND sede_id = ?", Integer.class, sedeId);
        assertThat(eventos).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT estado FROM cupo WHERE id = ?", String.class, segundoCupo))
                .isEqualTo("DISPONIBLE");
    }

    @Test
    void guardaElIngresoEnLaBaseDeDatos() {
        Long sedeId = crearSedeConTarifas();

        Long cupoId = crearCupoDeCarro(sedeId, "C01");

        EventoAcceso evento = registrarIngreso.registrar(sedeId,
                new AdaptadorCamaraLpr(new ResultadoCamaraLpr("abc 123", 0.95)));

        Map<String, Object> fila = jdbc.queryForMap("SELECT * FROM evento_acceso WHERE id = ?", evento.id());
        assertThat(fila.get("placa")).isEqualTo("ABC123");
        assertThat(fila.get("tipo")).isEqualTo("INGRESO");
        assertThat(fila.get("tipo_vehiculo")).isEqualTo(TipoVehiculo.CARRO.name());
        assertThat(fila.get("lectura_manual")).isEqualTo(false);
        assertThat(fila.get("sede_id")).isEqualTo(sedeId);
        assertThat(fila.get("cupo_id")).isEqualTo(cupoId);
        assertThat(evento.cupoId()).isEqualTo(cupoId);

        entityManager.flush();

        String estado = jdbc.queryForObject(
                "SELECT estado FROM cupo WHERE id = ?",
                String.class, cupoId);

        assertThat(estado).isEqualTo("OCUPADO");
        // La cámara entrega score 0.95 (escala 0 a 1); el adaptador lo guarda en la escala 0 a 100 del esquema.
        assertThat((BigDecimal) fila.get("confianza")).isEqualByComparingTo(new BigDecimal("95.00"));
    }

    @Test
    void guardaLaLecturaValidadaPorElOperadorConSuObservacion() {
        Long sedeId = crearSedeConTarifas();
        crearCupoDeCarro(sedeId, "C01");

        EventoAcceso evento = registrarIngreso.registrar(sedeId,
                new LectorValidadoPorOperador("ABC128", "ABC123", 40.0));

        Map<String, Object> fila = jdbc.queryForMap("SELECT * FROM evento_acceso WHERE id = ?", evento.id());
        assertThat(fila.get("placa")).isEqualTo("ABC123");
        assertThat(fila.get("lectura_manual")).isEqualTo(true);
        assertThat(fila.get("motivo")).isEqualTo("Lectura corregida por el operador: la cámara leyó ABC128");
    }
}
