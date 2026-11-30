package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCupos;
import co.edu.uam.parqueadero.dominio.excepciones.ParqueaderoLlenoException;
import co.edu.uam.parqueadero.dominio.excepciones.CupoNoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/** Caso de uso HU-04: asigna y libera los cupos de una sede según el tipo de vehículo (F-07). */
@Service
public class ControlCupos {

    private final RepositorioCupos repositorioCupos;

    /**
     * Crea el control de cupos.
     *
     * @param repositorioCupos puerto de persistencia de los cupos
     */
    public ControlCupos(RepositorioCupos repositorioCupos) {
        this.repositorioCupos = Objects.requireNonNull(repositorioCupos);
    }

    /**
     * Cuenta los cupos disponibles.
     *
     * @param sedeId identificador de la sede
     * @param tipoVehiculo tipo de vehículo
     * @return cantidad de cupos disponibles
     */
    @Transactional(readOnly = true)
    public long consultarDisponibilidad(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        return repositorioCupos.contarDisponibles(
            sedeId, tipoVehiculo
        );
    }

    /**
     * Indica si queda al menos un cupo libre.
     *
     * @param sedeId identificador de la sede
     * @param tipoVehiculo tipo de vehículo
     * @return {@code true} si hay cupo
     */
    @Transactional(readOnly = true)
    public boolean hayDisponibilidad(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        return consultarDisponibilidad(
            sedeId, tipoVehiculo
        ) > 0;
    }

    /**
     * Ocupa el primer cupo disponible del tipo de vehículo (con bloqueo para evitar que dos ingresos tomen el mismo).
     *
     * @param sedeId identificador de la sede
     * @param tipoVehiculo tipo de vehículo
     * @return el cupo ocupado
     * @throws ParqueaderoLlenoException si no hay cupos ("LLENO")
     */
    @Transactional
    public Cupo asignarCupo(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        Cupo cupo = repositorioCupos
            .buscarDisponible(sedeId, tipoVehiculo)
            .orElseThrow(() ->
                new ParqueaderoLlenoException(tipoVehiculo)
            );

        cupo.ocupar();

        return repositorioCupos.guardar(cupo);
    }

    /**
     * Deja disponible un cupo ocupado (al salir el vehículo).
     *
     * @param cupoId identificador del cupo
     * @return el cupo liberado
     * @throws CupoNoEncontradoException si el cupo no existe
     */
    @Transactional
    public Cupo liberarCupo(Long cupoId) {

        Cupo cupo = repositorioCupos
            .buscarPorId(cupoId)
            .orElseThrow(() ->
                new CupoNoEncontradoException(cupoId)
            );

        cupo.liberar();

        return repositorioCupos.guardar(cupo);
    }
}
