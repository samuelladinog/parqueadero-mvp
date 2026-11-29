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
import co.edu.uam.parqueadero.dominio.puertos.LectorPlacas;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioSedes;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

public class RegistrarIngresoServicio {

    private final ClasificadorVehiculo clasificador;
    private final RepositorioSedes sedes;
    private final RepositorioEventos eventos;
    private final Clock reloj;
    private final ControlCupos controlCupos;

    public RegistrarIngresoServicio(ClasificadorVehiculo clasificador,
                                    RepositorioSedes sedes,
                                    RepositorioEventos eventos,
                                    Clock reloj,
                                    ControlCupos controlCupos) {
        this.clasificador = clasificador;
        this.sedes = sedes;
        this.eventos = eventos;
        this.reloj = reloj;
        this.controlCupos = controlCupos;
    }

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

        Cupo cupo = controlCupos.asignarCupo(sedeId, tipo);

        EventoAcceso ingreso = EventoAcceso.ingreso(
                sede, placa, tipo, lectura,
                LocalDateTime.now(reloj), cupo.getId());

        return eventos.guardar(ingreso);
    }
}
