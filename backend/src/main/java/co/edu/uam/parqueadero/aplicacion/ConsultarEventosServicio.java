package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaEventos;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ConsultarEventosServicio {

    private final RepositorioConsultaEventos repositorio;

    public ConsultarEventosServicio(RepositorioConsultaEventos repositorio) {
        this.repositorio = repositorio;
    }

    public List<EventoConsulta> consultar(String placa, LocalDate fecha) {
        String placaNormalizada = placa == null || placa.isBlank()
                ? null : Placa.normalizar(placa);

        return repositorio.consultar(placaNormalizada, fecha);
    }
}
