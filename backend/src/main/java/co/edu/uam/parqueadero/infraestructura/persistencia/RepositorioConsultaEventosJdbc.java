package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaEventos;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Consulta de eventos con SQL parametrizado (JdbcTemplate): solo agrega los filtros que llegan. */
@Repository
public class RepositorioConsultaEventosJdbc
        implements RepositorioConsultaEventos {

    private final JdbcTemplate jdbc;

    /**
     * Crea el adaptador.
     *
     * @param jdbc acceso JDBC
     */
    public RepositorioConsultaEventosJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<EventoConsulta> consultar(String placa, LocalDate fecha) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, sede_id, cupo_id, usuario_id,
                       placa, tipo_vehiculo, tipo, confianza,
                       lectura_manual, acceso_autorizado,
                       motivo, fecha_hora
                FROM evento_acceso
                WHERE 1 = 1
                """);

        List<Object> parametros = new ArrayList<>();

        if (placa != null) {
            sql.append(" AND placa = ?");
            parametros.add(placa);
        }

        if (fecha != null) {
            sql.append(" AND fecha_hora >= ? AND fecha_hora < ?");
            parametros.add(fecha.atStartOfDay());
            parametros.add(fecha.plusDays(1).atStartOfDay());
        }

        sql.append(" ORDER BY fecha_hora DESC, id DESC");

        return jdbc.query(sql.toString(), (rs, fila) ->
                new EventoConsulta(
                        rs.getLong("id"),
                        rs.getLong("sede_id"),
                        rs.getObject("cupo_id", Long.class),
                        rs.getObject("usuario_id", Long.class),
                        rs.getString("placa"),
                        rs.getString("tipo_vehiculo"),
                        rs.getString("tipo"),
                        rs.getBigDecimal("confianza"),
                        rs.getBoolean("lectura_manual"),
                        rs.getBoolean("acceso_autorizado"),
                        rs.getString("motivo"),
                        rs.getObject("fecha_hora", LocalDateTime.class)
                ), parametros.toArray());
    }
}
