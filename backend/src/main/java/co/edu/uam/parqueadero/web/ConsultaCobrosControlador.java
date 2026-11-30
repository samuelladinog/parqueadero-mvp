package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobrosServicio;
import co.edu.uam.parqueadero.dominio.modelo.CobroConsulta;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Consulta de cobros para el administrador (HU-10): {@code GET /api/admin/cobros}. */
@RestController
@RequestMapping("/api/admin/cobros")
public class ConsultaCobrosControlador {

    private final ConsultarCobrosServicio servicio;

    /**
     * Crea el controlador.
     *
     * @param servicio consulta de cobros
     */
    public ConsultaCobrosControlador(ConsultarCobrosServicio servicio) {
        this.servicio = servicio;
    }

    /**
     * {@return los cobros encontrados, o el mensaje "Sin registros"}
     *
     * @param placa placa (opcional)
     * @param fecha día operativo en formato ISO (opcional)
     * @param estado estado del cobro (opcional)
     */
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

    /**
     * Resultado de la consulta.
     *
     * @param mensaje "Consulta exitosa" o "Sin registros"
     * @param total cantidad de registros
     * @param registros cobros encontrados
     */
    public record ConsultaRespuesta(
            String mensaje,
            int total,
            List<CobroConsulta> registros) {
    }
}
