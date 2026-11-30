package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.clasificacion.ClasificadorVehiculo;
import co.edu.uam.parqueadero.dominio.cobro.DecisionBarrera;
import co.edu.uam.parqueadero.dominio.cobro.DiaOperativo;
import co.edu.uam.parqueadero.dominio.excepciones.LecturaDudosaException;
import co.edu.uam.parqueadero.dominio.excepciones.SedeNoEncontradaException;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.LecturaPlaca;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.Sede;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.modelo.TipoEvento;
import co.edu.uam.parqueadero.dominio.puertos.BloqueoDePlaca;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaCobros;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import co.edu.uam.parqueadero.dominio.puertos.LectorPlacas;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioSedes;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Caso de uso F-05: el carril de salida lee la placa y decide si la barrera abre (RN-06).
 * <ul>
 *     <li>Usa los mismos lectores que el ingreso (cámara, digitación o validación del operador).</li>
 *     <li>Si la placa tiene un cobro pendiente, la barrera no abre y se informa el motivo; no se registra nada.</li>
 *     <li>Si abre, libera el cupo que ocupaba el vehículo (HU-04) y registra el evento SALIDA con ese cupo. Con el pase vigente el vehículo puede volver a entrar sin cobro nuevo
 *         (RN-05, lo garantiza la generación del cobro).</li>
 * </ul>
 * Solo depende de {@link ConsultaCobros} y {@link ConsultaEventos}: el carril de salida no puede modificar
 * cobros, tarifas ni el historial de eventos.
 */
public class RegistrarSalidaServicio {

    private final ClasificadorVehiculo clasificador;
    private final RepositorioSedes sedes;
    private final ConsultaCobros cobros;
    private final RepositorioEventos eventos;
    private final ConsultaEventos historial;
    private final ControlCupos controlCupos;
    private final BloqueoDePlaca bloqueo;
    private final Clock reloj;

    /**
     * Crea el caso de uso de salida.
     *
     * @param clasificador clasificador de vehículos por placa
     * @param sedes puerto de sedes
     * @param cobros lectura de cobros
     * @param eventos puerto de escritura de eventos
     * @param historial lectura de eventos para saber qué cupo ocupa el vehículo
     * @param controlCupos control de cupos
     * @param reloj reloj de la operación
     * @param bloqueo bloqueo por placa que ordena las lecturas simultáneas del mismo vehículo
     */
    public RegistrarSalidaServicio(ClasificadorVehiculo clasificador, RepositorioSedes sedes, ConsultaCobros cobros,
                                   RepositorioEventos eventos, ConsultaEventos historial, ControlCupos controlCupos,
                                   Clock reloj, BloqueoDePlaca bloqueo) {
        this.clasificador = clasificador;
        this.sedes = sedes;
        this.cobros = cobros;
        this.eventos = eventos;
        this.historial = historial;
        this.controlCupos = controlCupos;
        this.reloj = reloj;
        this.bloqueo = bloqueo;
    }

    /**
     * Lee la placa en la salida y decide si la barrera abre.
     *
     * @param sedeId identificador de la sede
     * @param lector cámara, digitación o validación del operador
     * @return la decisión de la barrera, la placa leída y el evento SALIDA si abrió
     * @throws LecturaDudosaException si la confianza no alcanza el umbral de la sede
     */
    @Transactional
    public Resultado registrar(Long sedeId, LectorPlacas lector) {
        Sede sede = sedes.buscarPorId(sedeId).orElseThrow(() -> new SedeNoEncontradaException(sedeId));
        LecturaPlaca lectura = lector.leer();
        Placa placa = Placa.de(lectura.textoLeido());
        TipoVehiculo tipo = clasificador.clasificar(placa);
        if (!sede.aceptaAutomaticamente(lectura)) {
            throw new LecturaDudosaException(placa, lectura.confianza(), sede.umbralConfianza());
        }

        bloqueo.bloquear(sede.id(), placa);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        DecisionBarrera decision = DecisionBarrera.para(
                cobros.buscarPendienteMasReciente(placa, sede.id()),
                cobros.buscar(placa, sede.id(), DiaOperativo.de(ahora)));

        if (!decision.abre()) {
            return new Resultado(decision, placa, Optional.empty());
        }
        Long cupoLiberado = liberarCupoOcupado(placa, sede.id());
        EventoAcceso salida = eventos.guardar(EventoAcceso.salida(sede, placa, tipo, lectura, ahora, cupoLiberado));
        return new Resultado(decision, placa, Optional.of(salida));
    }

    /**
     * Si el último evento de la placa es un ingreso con cupo, ese cupo sigue ocupado por el vehículo y se libera.
     * Si ya había salido (o entró sin cupo), no hay nada que liberar.
     */
    private Long liberarCupoOcupado(Placa placa, Long sedeId) {
        return historial.ultimoEvento(placa, sedeId)
                .filter(evento -> evento.tipo() == TipoEvento.INGRESO && evento.cupoId() != null)
                .map(evento -> controlCupos.liberarCupo(evento.cupoId()).getId())
                .orElse(null);
    }

    /**
     * Resultado de la lectura en la salida.
     *
     * @param decision si la barrera abre y por qué
     * @param placa placa leída
     * @param salida el evento SALIDA registrado, vacío si la barrera no abrió
     */
    public record Resultado(DecisionBarrera decision, Placa placa, Optional<EventoAcceso> salida) {
    }
}
