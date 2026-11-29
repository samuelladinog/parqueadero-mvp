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
import co.edu.uam.parqueadero.dominio.puertos.ConsultaCobros;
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
 *     <li>Si abre, registra el evento SALIDA. Con el pase vigente el vehículo puede volver a entrar sin cobro nuevo
 *         (RN-05, lo garantiza la generación del cobro).</li>
 * </ul>
 * Solo depende de {@link ConsultaCobros}: el carril de salida no puede modificar cobros ni tarifas.
 */
public class RegistrarSalidaServicio {

    private final ClasificadorVehiculo clasificador;
    private final RepositorioSedes sedes;
    private final ConsultaCobros cobros;
    private final RepositorioEventos eventos;
    private final Clock reloj;

    public RegistrarSalidaServicio(ClasificadorVehiculo clasificador, RepositorioSedes sedes, ConsultaCobros cobros,
                                   RepositorioEventos eventos, Clock reloj) {
        this.clasificador = clasificador;
        this.sedes = sedes;
        this.cobros = cobros;
        this.eventos = eventos;
        this.reloj = reloj;
    }

    @Transactional
    public Resultado registrar(Long sedeId, LectorPlacas lector) {
        Sede sede = sedes.buscarPorId(sedeId).orElseThrow(() -> new SedeNoEncontradaException(sedeId));
        LecturaPlaca lectura = lector.leer();
        Placa placa = Placa.de(lectura.textoLeido());
        TipoVehiculo tipo = clasificador.clasificar(placa);
        if (!sede.aceptaAutomaticamente(lectura)) {
            throw new LecturaDudosaException(placa, lectura.confianza(), sede.umbralConfianza());
        }

        LocalDateTime ahora = LocalDateTime.now(reloj);
        DecisionBarrera decision = DecisionBarrera.para(
                cobros.buscarPendienteMasReciente(placa, sede.id()),
                cobros.buscar(placa, sede.id(), DiaOperativo.de(ahora)));

        if (!decision.abre()) {
            return new Resultado(decision, placa, Optional.empty());
        }
        EventoAcceso salida = eventos.guardar(EventoAcceso.salida(sede, placa, tipo, lectura, ahora));
        return new Resultado(decision, placa, Optional.of(salida));
    }

    /** @param salida el evento SALIDA registrado, vacío si la barrera no abrió */
    public record Resultado(DecisionBarrera decision, Placa placa, Optional<EventoAcceso> salida) {
    }
}
