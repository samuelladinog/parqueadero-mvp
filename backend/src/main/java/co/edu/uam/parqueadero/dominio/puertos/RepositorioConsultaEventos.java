package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import java.time.LocalDate;
import java.util.List;

public interface RepositorioConsultaEventos {

    List<EventoConsulta> consultar(String placa, LocalDate fecha);
}
