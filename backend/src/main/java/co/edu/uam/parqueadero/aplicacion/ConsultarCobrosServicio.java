package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaCobros;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Caso de uso HU-10: consulta de cobros para el administrador, con filtros opcionales. */
@Service
public class ConsultarCobrosServicio {

    private final RepositorioConsultaCobros repositorio;

    /**
     * Crea el servicio.
     *
     * @param repositorio puerto de lectura de cobros
     */
    public ConsultarCobrosServicio(RepositorioConsultaCobros repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Consulta cobros filtrando por placa, día operativo y estado. Los filtros vacíos se ignoran.
     *
     * @param placa placa a buscar; se normaliza (opcional)
     * @param fecha día operativo (opcional)
     * @param estado estado del cobro, por ejemplo PENDIENTE o PAGADO (opcional)
     * @return cobros encontrados, del más reciente al más antiguo
     */
    public List<CobroConsulta> consultar(
            String placa, LocalDate fecha, String estado) {

        String placaNormalizada = placa == null || placa.isBlank()
                ? null : Placa.normalizar(placa);

        String estadoNormalizado = estado == null || estado.isBlank()
                ? null : estado.trim().toUpperCase(Locale.ROOT);

        return repositorio.consultar(
                placaNormalizada, fecha, estadoNormalizado);
    }
}
