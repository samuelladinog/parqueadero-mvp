package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

import java.util.Optional;

/** Puerto de persistencia de los cupos (HU-04). */
public interface RepositorioCupos {

    /**
     * {@return el primer cupo disponible, o vacío si no hay}
     *
     * @param sedeId sede
     * @param tipoVehiculo tipo de vehículo
     */
    Optional<Cupo> buscarDisponible(
        Long sedeId, TipoVehiculo tipoVehiculo
    );

    /**
     * {@return el cupo, o vacío si no existe}
     *
     * @param id identificador del cupo
     */
    Optional<Cupo> buscarPorId(Long id);

    /**
     * {@return cantidad de cupos disponibles}
     *
     * @param sedeId sede
     * @param tipoVehiculo tipo de vehículo
     */
    long contarDisponibles(
        Long sedeId, TipoVehiculo tipoVehiculo
    );

    /**
     * {@return el cupo guardado}
     *
     * @param cupo cupo a guardar
     */
    Cupo guardar(Cupo cupo);
}