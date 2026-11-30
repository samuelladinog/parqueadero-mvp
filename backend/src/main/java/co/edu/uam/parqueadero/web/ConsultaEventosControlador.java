package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.ConsultarEventosServicio;
import co.edu.uam.parqueadero.dominio.modelo.EventoConsulta;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Consulta de ingresos y salidas para el administrador (HU-10): {@code GET /api/admin/eventos}. */
@RestController
@RequestMapping("/api/admin/eventos")
public class ConsultaEventosControlador {

    private final ConsultarEventosServicio servicio;

    /**
     * Crea el controlador.
     *
     * @param servicio consulta de eventos
     */
    public ConsultaEventosControlador(ConsultarEventosServicio servicio) {
        this.servicio = servicio;
    }

    /**
     * {@return los eventos encontrados, o el mensaje "Sin registros"}
     *
     * @param placa placa (opcional)
     * @param fecha día calendario en formato ISO (opcional)
     */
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

    /**
     * Resultado de la consulta.
     *
     * @param mensaje "Consulta exitosa" o "Sin registros"
     * @param total cantidad de registros
     * @param registros eventos encontrados
     */
    public record ConsultaRespuesta(
            String mensaje,
            int total,
            List<EventoConsulta> registros) {
    }
}
