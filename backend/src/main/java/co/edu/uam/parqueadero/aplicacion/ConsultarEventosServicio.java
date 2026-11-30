package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaEventos;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

/** Caso de uso HU-10: consulta de ingresos y salidas para el administrador, con filtros opcionales. */
@Service
public class ConsultarEventosServicio {

    private final RepositorioConsultaEventos repositorio;

    /**
     * Crea el servicio.
     *
     * @param repositorio puerto de lectura de eventos
     */
    public ConsultarEventosServicio(RepositorioConsultaEventos repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Consulta eventos de acceso filtrando por placa y día calendario. Los filtros vacíos se ignoran.
     *
     * @param placa placa a buscar; se normaliza (opcional)
     * @param fecha día calendario (opcional)
     * @return eventos encontrados, del más reciente al más antiguo
     */
    public List<EventoConsulta> consultar(String placa, LocalDate fecha) {
        String placaNormalizada = placa == null || placa.isBlank()
                ? null : Placa.normalizar(placa);

        return repositorio.consultar(placaNormalizada, fecha);
    }
}
