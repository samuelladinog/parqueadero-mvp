package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import java.time.LocalDate;
import java.util.List;

/** Puerto de lectura para la consulta de cobros del administrador (HU-10). */
public interface RepositorioConsultaCobros {

    /**
     * {@return cobros encontrados}
     *
     * @param placa placa normalizada, o null para todas
     * @param fecha día operativo, o null para todos
     * @param estado estado del cobro, o null para todos
     */
    List<CobroConsulta> consultar(
            String placa, LocalDate fecha, String estado);
}
