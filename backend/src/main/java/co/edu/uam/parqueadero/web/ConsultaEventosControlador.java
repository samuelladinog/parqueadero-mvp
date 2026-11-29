package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.ConsultarEventosServicio;
import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/eventos")
public class ConsultaEventosControlador {

    private final ConsultarEventosServicio servicio;

    public ConsultaEventosControlador(ConsultarEventosServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ConsultaRespuesta consultar(
            @RequestParam(required = false) String placa,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha) {

        List<EventoConsulta> eventos = servicio.consultar(placa, fecha);

        return new ConsultaRespuesta(
                eventos.isEmpty() ? "Sin registros" : "Consulta exitosa",
                eventos.size(),
                eventos
        );
    }

    public record ConsultaRespuesta(
            String mensaje,
            int total,
            List<EventoConsulta> registros) {
    }
}
