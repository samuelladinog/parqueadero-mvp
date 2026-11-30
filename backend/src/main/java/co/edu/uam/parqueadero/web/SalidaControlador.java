package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.RegistrarSalidaServicio;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.LectorManual;
import co.edu.uam.parqueadero.infraestructura.lector.LectorValidadoPorOperador;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import co.edu.uam.parqueadero.web.IngresoControlador.EventoRespuesta;
import co.edu.uam.parqueadero.web.IngresoControlador.LecturaCamaraSolicitud;
import co.edu.uam.parqueadero.web.IngresoControlador.LecturaManualSolicitud;
import co.edu.uam.parqueadero.web.IngresoControlador.ValidacionOperadorSolicitud;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Carril de salida (F-05). Responde siempre 200 con la decisión de la barrera: {@code abre} y el {@code motivo}
 * que muestra la interfaz. Una barrera cerrada no es un error, es una decisión del negocio (RN-06).
 */
@RestController
@RequestMapping("/api/sedes/{sedeId}/salidas")
public class SalidaControlador {

    private final RegistrarSalidaServicio registrarSalida;

    public SalidaControlador(RegistrarSalidaServicio registrarSalida) {
        this.registrarSalida = registrarSalida;
    }

    @PostMapping("/camara")
    public SalidaRespuesta desdeCamara(@PathVariable Long sedeId, @Valid @RequestBody LecturaCamaraSolicitud solicitud) {
        var lector = new AdaptadorCamaraLpr(new ResultadoCamaraLpr(solicitud.plate(), solicitud.score()));
        return SalidaRespuesta.desde(registrarSalida.registrar(sedeId, lector));
    }

    @PostMapping("/manual")
    public SalidaRespuesta manual(@PathVariable Long sedeId, @Valid @RequestBody LecturaManualSolicitud solicitud) {
        return SalidaRespuesta.desde(registrarSalida.registrar(sedeId, new LectorManual(solicitud.placa())));
    }

    @PostMapping("/validacion")
    public SalidaRespuesta validada(@PathVariable Long sedeId,
                                    @Valid @RequestBody ValidacionOperadorSolicitud solicitud) {
        var lector = new LectorValidadoPorOperador(
                solicitud.placaLeida(), solicitud.placaConfirmada(), solicitud.confianza());
        return SalidaRespuesta.desde(registrarSalida.registrar(sedeId, lector));
    }

    /** @param evento el evento SALIDA registrado, o null si la barrera no abrió */
    public record SalidaRespuesta(boolean abre, String motivo, String placa, EventoRespuesta evento) {

        static SalidaRespuesta desde(RegistrarSalidaServicio.Resultado resultado) {
            return new SalidaRespuesta(resultado.decision().abre(), resultado.decision().motivo(),
                    resultado.placa().valor(), resultado.salida().map(EventoRespuesta::desde).orElse(null));
        }
    }
}
