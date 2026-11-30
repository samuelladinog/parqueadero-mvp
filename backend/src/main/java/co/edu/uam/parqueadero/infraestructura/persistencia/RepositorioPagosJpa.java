package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.cobro.Pago;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioPagos;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementa el puerto {@link RepositorioPagos} con Spring Data JPA.
 */
@Repository
public class RepositorioPagosJpa implements RepositorioPagos {

    private final PagoJpaRepositorio jpa;

    /**
     * Crea el adaptador.
     *
     * @param jpa repositorio Spring Data de pagos
     */
    public RepositorioPagosJpa(PagoJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Pago> buscarPorClave(String claveIdempotencia) {
        return jpa.findByClaveIdempotencia(claveIdempotencia).map(PagoEntidad::aDominio);
    }

    @Override
    public Optional<Pago> buscarPorCobro(Long cobroId) {
        return jpa.findByCobroId(cobroId).map(PagoEntidad::aDominio);
    }

    @Override
    public Pago guardar(Pago pago) {
        return jpa.save(PagoEntidad.desde(pago)).aDominio();
    }
}
