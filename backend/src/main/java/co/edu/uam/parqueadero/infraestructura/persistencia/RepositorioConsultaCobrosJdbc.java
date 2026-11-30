package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaCobros;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Consulta de cobros con SQL parametrizado (JdbcTemplate): solo agrega los filtros que llegan. */
@Repository
public class RepositorioConsultaCobrosJdbc
        implements RepositorioConsultaCobros {

    private final JdbcTemplate jdbc;

    /**
     * Crea el adaptador.
     *
     * @param jdbc acceso JDBC
     */
    public RepositorioConsultaCobrosJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CobroConsulta> consultar(
            String placa, LocalDate fecha, String estado) {

        StringBuilder sql = new StringBuilder("""
                SELECT id, placa, sede_id, tarifa_id,
                       dia_operativo, valor, estado, fecha_creacion
                FROM cobro
                WHERE 1 = 1
                """);

        List<Object> parametros = new ArrayList<>();

        if (placa != null) {
            sql.append(" AND placa = ?");
            parametros.add(placa);
        }

        if (fecha != null) {
            sql.append(" AND dia_operativo = ?");
            parametros.add(fecha);
        }

        if (estado != null) {
            sql.append(" AND estado = ?");
            parametros.add(estado);
        }

        sql.append(" ORDER BY fecha_creacion DESC, id DESC");

        return jdbc.query(sql.toString(), (rs, fila) ->
                new CobroConsulta(
                        rs.getLong("id"),
                        rs.getString("placa"),
                        rs.getLong("sede_id"),
                        rs.getLong("tarifa_id"),
                        rs.getObject("dia_operativo", LocalDate.class),
                        rs.getBigDecimal("valor"),
                        rs.getString("estado"),
                        rs.getObject("fecha_creacion", LocalDateTime.class)
                ), parametros.toArray());
    }
}
