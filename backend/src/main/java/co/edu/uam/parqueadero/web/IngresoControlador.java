package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.LectorManual;
import co.edu.uam.parqueadero.infraestructura.lector.LectorValidadoPorOperador;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * Ingreso de vehículos (F-01, F-06). Tres entradas que usan el mismo caso de uso con lectores distintos:
 * la cámara (o su simulador), la digitación del operador y la validación de una lectura dudosa.
 */
@RestController
@RequestMapping("/api/sedes/{sedeId}/ingresos")
public class IngresoControlador {

    private final RegistrarIngresoServicio registrarIngreso;

    /**
     * Crea el controlador.
     *
     * @param registrarIngreso caso de uso de ingreso
     */
    public IngresoControlador(RegistrarIngresoServicio registrarIngreso) {
        this.registrarIngreso = registrarIngreso;
    }

    /**
     * Lectura que envía la cámara LPR en su propio formato: {"plate": "ABC 123", "score": 0.95}.
     *
     * @param sedeId identificador de la sede
     * @param solicitud cuerpo de la petición
     * @return el evento INGRESO registrado
     */
    @PostMapping("/camara")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoRespuesta registrarDesdeCamara(@PathVariable Long sedeId,
                                                @Valid @RequestBody LecturaCamaraSolicitud solicitud) {
        var lector = new AdaptadorCamaraLpr(new ResultadoCamaraLpr(solicitud.plate(), solicitud.score()));
        return EventoRespuesta.desde(registrarIngreso.registrar(sedeId, lector));
    }

    /**
     * Placa digitada por el operador: {"placa": "ABC123"}.
     *
     * @param sedeId identificador de la sede
     * @param solicitud cuerpo de la petición
     * @return el evento INGRESO registrado
     */
    @PostMapping("/manual")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoRespuesta registrarManual(@PathVariable Long sedeId,
                                           @Valid @RequestBody LecturaManualSolicitud solicitud) {
        return EventoRespuesta.desde(registrarIngreso.registrar(sedeId, new LectorManual(solicitud.placa())));
    }

    /**
     *
     * El operador resuelve una lectura dudosa (respuesta 409 de /camara): confirma la placa leída
     * o la corrige. {"placaLeida": "ABC128", "placaConfirmada": "ABC123", "confianza": 40.0}
     *
     * @param sedeId identificador de la sede
     * @param solicitud cuerpo de la petición
     * @return el evento INGRESO registrado
     */
    @PostMapping("/validacion")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoRespuesta registrarValidada(@PathVariable Long sedeId,
                                             @Valid @RequestBody ValidacionOperadorSolicitud solicitud) {
        var lector = new LectorValidadoPorOperador(
                solicitud.placaLeida(), solicitud.placaConfirmada(), solicitud.confianza());
        return EventoRespuesta.desde(registrarIngreso.registrar(sedeId, lector));
    }

    /**
     * Lectura en el formato de la cámara LPR.
     *
     * @param plate placa leída
     * @param score confianza de 0 a 1
     */
    public record LecturaCamaraSolicitud(@NotBlank String plate, @NotNull Double score) {
    }

    /**
     * Placa digitada.
     *
     * @param placa placa
     */
    public record LecturaManualSolicitud(@NotBlank String placa) {
    }

    /**
     * Lectura dudosa validada por el operador.
     *
     * @param placaLeida placa que leyó la cámara
     * @param placaConfirmada placa que confirmó o corrigió el operador
     * @param confianza confianza original (0 a 100)
     */
    public record ValidacionOperadorSolicitud(String placaLeida, @NotBlank String placaConfirmada,
                                              @NotNull Double confianza) {
    }

    /**
     * Evento de acceso registrado.
     *
     * @param id identificador
     * @param sedeId sede
     * @param placa placa
     * @param tipoVehiculo carro o moto
     * @param tipo INGRESO o SALIDA
     * @param confianza confianza (0 a 100)
     * @param lecturaManual si el operador intervino
     * @param observacion rastro de la acción manual
     * @param fechaHora momento del evento
     */
    public record EventoRespuesta(Long id, Long sedeId, String placa, String tipoVehiculo, String tipo,
                                  double confianza, boolean lecturaManual, String observacion,
                                  LocalDateTime fechaHora) {

        /**
         * Convierte el evento del dominio.
         *
         * @param evento evento del dominio
         * @return la respuesta
         */
        static EventoRespuesta desde(EventoAcceso evento) {
            return new EventoRespuesta(evento.id(), evento.sedeId(), evento.placa().valor(),
                    evento.tipoVehiculo().name(), evento.tipo().name(), evento.confianza(),
                    evento.lecturaManual(), evento.observacion(), evento.fechaHora());
        }
    }
}
