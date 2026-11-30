package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.clasificacion.ClasificadorVehiculo;
import co.edu.uam.parqueadero.dominio.excepciones.LecturaDudosaException;
import co.edu.uam.parqueadero.dominio.excepciones.SedeNoEncontradaException;
import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.LecturaPlaca;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.Sede;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.excepciones.VehiculoYaIngresadoException;
import co.edu.uam.parqueadero.dominio.modelo.TipoEvento;
import co.edu.uam.parqueadero.dominio.puertos.BloqueoDePlaca;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import co.edu.uam.parqueadero.dominio.puertos.LectorPlacas;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioSedes;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Caso de uso F-01: registrar el ingreso de un vehículo a partir de la placa leída.
 * <ol>
 *     <li>Lee la placa con el lector recibido (cámara, simulador o digitación).</li>
 *     <li>Normaliza la placa y la clasifica; un formato inválido se rechaza.</li>
 *     <li>Si la confianza no alcanza el umbral de la sede, no registra nada y pide validación (HU-03).</li>
 *     <li>Bloquea la placa en la sede y, si ya tiene un ingreso sin salida, la rechaza: no puede ocupar dos cupos,
 *         ni siquiera con dos lecturas simultáneas.</li>
 *     <li>Asigna un cupo disponible del tipo de vehículo; si no hay, rechaza con LLENO (HU-04).</li>
 *     <li>Genera el cobro del día operativo si es el primer ingreso (HU-07).</li>
 *     <li>Registra el evento INGRESO con la fecha y hora del reloj inyectado.</li>
 * </ol>
 * El cupo, el cobro y el evento se guardan en la misma transacción: si falla uno, no queda ninguno.
 */
public class RegistrarIngresoServicio {

    private final ClasificadorVehiculo clasificador;
    private final RepositorioSedes sedes;
    private final RepositorioEventos eventos;
    private final GenerarCobroServicio generarCobro;
    private final Clock reloj;
    private final ControlCupos controlCupos;
    private final ConsultaEventos historial;
    private final BloqueoDePlaca bloqueo;

    /**
     * Crea el caso de uso de ingreso.
     *
     * @param clasificador clasificador de vehículos por placa
     * @param sedes puerto de sedes
     * @param eventos puerto de escritura de eventos
     * @param generarCobro caso de uso que genera el cobro del día
     * @param reloj reloj de la operación
     * @param controlCupos control de cupos
     * @param historial lectura de eventos para detectar un vehículo ya adentro
     * @param bloqueo bloqueo por placa que evita dos ingresos simultáneos del mismo vehículo
     */
    public RegistrarIngresoServicio(ClasificadorVehiculo clasificador, RepositorioSedes sedes,
                                    RepositorioEventos eventos, GenerarCobroServicio generarCobro, Clock reloj,
                                    ControlCupos controlCupos, ConsultaEventos historial,
                                    BloqueoDePlaca bloqueo) {
        this.clasificador = clasificador;
        this.sedes = sedes;
        this.eventos = eventos;
        this.generarCobro = generarCobro;
        this.reloj = reloj;
        this.controlCupos = controlCupos;
        this.historial = historial;
        this.bloqueo = bloqueo;
    }

    /**
     * Registra el ingreso de un vehículo leyendo su placa con el lector dado.
     *
     * @param sedeId identificador de la sede
     * @param lector cámara, digitación o validación del operador
     * @return el evento INGRESO guardado, con su cupo
     * @throws LecturaDudosaException si la confianza no alcanza el umbral de la sede
     * @throws VehiculoYaIngresadoException si la placa ya está dentro
     * @throws co.edu.uam.parqueadero.dominio.excepciones.ParqueaderoLlenoException si no hay cupo para el tipo de vehículo
     */
    @Transactional
    public EventoAcceso registrar(Long sedeId, LectorPlacas lector) {
        Sede sede = sedes.buscarPorId(sedeId)
                .orElseThrow(() -> new SedeNoEncontradaException(sedeId));

        LecturaPlaca lectura = lector.leer();
        Placa placa = Placa.de(lectura.textoLeido());
        TipoVehiculo tipo = clasificador.clasificar(placa);

        if (!sede.aceptaAutomaticamente(lectura)) {
            throw new LecturaDudosaException(
                    placa, lectura.confianza(), sede.umbralConfianza());
        }

        bloqueo.bloquear(sede.id(), placa);
        boolean yaEstaDentro = historial.ultimoEvento(placa, sede.id())
                .filter(evento -> evento.tipo() == TipoEvento.INGRESO).isPresent();
        if (yaEstaDentro) {
            throw new VehiculoYaIngresadoException(placa);
        }

        Cupo cupo = controlCupos.asignarCupo(sedeId, tipo);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        generarCobro.generarParaIngreso(sede.id(), placa, tipo, ahora);
        EventoAcceso ingreso = EventoAcceso.ingreso(sede, placa, tipo, lectura, ahora, cupo.getId());
        return eventos.guardar(ingreso);
    }
}
