package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import java.time.LocalDate;
import java.util.List;

public interface RepositorioConsultaCobros {

    List<CobroConsulta> consultar(
            String placa, LocalDate fecha, String estado);
}
