package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.EstadoCupo;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

/** Repositorio Spring Data de la tabla {@code cupo}; bloquea la fila al leerla para asignar o liberar. */
public interface RepositorioCuposJpa
        extends JpaRepository<CupoEntidad, Long> {

    /**
     * Primer cupo en un estado, bloqueado hasta el fin de la transacción.
     *
     * @param sedeId sede
     * @param tipoVehiculo tipo de vehículo
     * @param estado estado buscado
     * @return el cupo, o vacío
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CupoEntidad>
        findFirstBySedeIdAndTipoVehiculoAndEstadoOrderByIdAsc(
            Long sedeId,
            TipoVehiculo tipoVehiculo,
            EstadoCupo estado
        );

    /**
     * {@return cantidad de cupos en ese estado}
     *
     * @param sedeId sede
     * @param tipoVehiculo tipo de vehículo
     * @param estado estado buscado
     */
    long countBySedeIdAndTipoVehiculoAndEstado(
        Long sedeId,
        TipoVehiculo tipoVehiculo,
        EstadoCupo estado
    );

    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CupoEntidad> findById(Long id);
}