package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobrosServicio;
import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/cobros")
public class ConsultaCobrosControlador {

    private final ConsultarCobrosServicio servicio;

    public ConsultaCobrosControlador(ConsultarCobrosServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ConsultaRespuesta consultar(
            @RequestParam(required = false) String placa,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            @RequestParam(required = false) String estado) {

        List<CobroConsulta> cobros =
                servicio.consultar(placa, fecha, estado);

        return new ConsultaRespuesta(
                cobros.isEmpty() ? "Sin registros" : "Consulta exitosa",
                cobros.size(),
                cobros
        );
    }

    public record ConsultaRespuesta(
            String mensaje,
            int total,
            List<CobroConsulta> registros) {
    }
}
