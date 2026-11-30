package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaCobros;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class ConsultarCobrosServicio {

    private final RepositorioConsultaCobros repositorio;

    public ConsultarCobrosServicio(RepositorioConsultaCobros repositorio) {
        this.repositorio = repositorio;
    }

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
