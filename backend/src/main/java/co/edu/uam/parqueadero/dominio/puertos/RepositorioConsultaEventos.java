package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import java.time.LocalDate;
import java.util.List;

/** Puerto de lectura para la consulta de eventos del administrador (HU-10). */
public interface RepositorioConsultaEventos {

    /**
     * {@return eventos encontrados}
     *
     * @param placa placa normalizada, o null para todas
     * @param fecha día calendario, o null para todos
     */
    List<EventoConsulta> consultar(String placa, LocalDate fecha);
}
