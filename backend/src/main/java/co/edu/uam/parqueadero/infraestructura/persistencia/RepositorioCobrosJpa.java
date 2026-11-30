package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.cobro.EstadoCobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCobros;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Implementa el puerto {@link RepositorioCobros} con Spring Data JPA.
 */
@Repository
public class RepositorioCobrosJpa implements RepositorioCobros {

    private final CobroJpaRepositorio jpa;

    /**
     * Crea el adaptador.
     *
     * @param jpa repositorio Spring Data de cobros
     */
    public RepositorioCobrosJpa(CobroJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Cobro> buscar(Placa placa, Long sedeId, LocalDate diaOperativo) {
        return jpa.findByPlacaAndSedeIdAndDiaOperativo(placa.valor(), sedeId, diaOperativo)
                .map(CobroEntidad::aDominio);
    }

    @Override
    public Optional<Cobro> buscarPendienteMasReciente(Placa placa, Long sedeId) {
        return jpa.findFirstByPlacaAndSedeIdAndEstadoOrderByDiaOperativoDesc(
                        placa.valor(), sedeId, EstadoCobro.PENDIENTE.nombre())
                .map(CobroEntidad::aDominio);
    }

    @Override
    public Optional<Cobro> buscarPorId(Long id) {
        return jpa.findById(id).map(CobroEntidad::aDominio);
    }

    @Override
    public Optional<Cobro> bloquearPorId(Long id) {
        return jpa.bloquearPorId(id).map(CobroEntidad::aDominio);
    }

    @Override
    public Cobro guardar(Cobro cobro) {
        CobroEntidad entidad = cobro.id() == null
                ? CobroEntidad.nueva(cobro)
                : jpa.findById(cobro.id()).orElseThrow(
                        () -> new IllegalStateException("El cobro " + cobro.id() + " ya no existe"));
        entidad.actualizarEstado(cobro);
        return jpa.save(entidad).aDominio();
    }
}
