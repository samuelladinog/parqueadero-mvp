package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.EstadoCupo;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCupos;

import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Implementa el puerto {@link RepositorioCupos} con Spring Data JPA. */
@Repository
public class AdaptadorRepositorioCupos implements RepositorioCupos {

    private final RepositorioCuposJpa jpaRepository;

    /**
     * Crea el adaptador.
     *
     * @param jpaRepository repositorio Spring Data de cupos
     */
    public AdaptadorRepositorioCupos(RepositorioCuposJpa jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Cupo> buscarDisponible(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        return jpaRepository
            .findFirstBySedeIdAndTipoVehiculoAndEstadoOrderByIdAsc(
                sedeId,
                tipoVehiculo,
                EstadoCupo.DISPONIBLE
            )
            .map(CupoEntidad::aDominio);
    }

    @Override
    public Optional<Cupo> buscarPorId(Long id) {
        return jpaRepository.findById(id)
            .map(CupoEntidad::aDominio);
    }

    @Override
    public long contarDisponibles(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        return jpaRepository.countBySedeIdAndTipoVehiculoAndEstado(
            sedeId,
            tipoVehiculo,
            EstadoCupo.DISPONIBLE
        );
    }

    @Override
    public Cupo guardar(Cupo cupo) {
        CupoEntidad entidad = new CupoEntidad(cupo);

        return jpaRepository.save(entidad).aDominio();
    }
}