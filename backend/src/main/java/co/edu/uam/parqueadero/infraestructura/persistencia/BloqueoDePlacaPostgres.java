package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.BloqueoDePlaca;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Implementa {@link BloqueoDePlaca} con un bloqueo consultivo de PostgreSQL ({@code pg_advisory_xact_lock}):
 * la clave combina la sede y la placa, y el bloqueo se libera solo al terminar la transacción.
 */
@Repository
public class BloqueoDePlacaPostgres implements BloqueoDePlaca {

    private final JdbcTemplate jdbc;

    /**
     * Crea el adaptador.
     *
     * @param jdbc acceso JDBC; participa en la transacción del caso de uso
     */
    public BloqueoDePlacaPostgres(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void bloquear(Long sedeId, Placa placa) {
        jdbc.queryForList("SELECT pg_advisory_xact_lock(?, hashtext(?))", sedeId.intValue(), placa.valor());
    }
}
