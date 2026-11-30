package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Repositorio Spring Data de la tabla {@code pago}. */
interface PagoJpaRepositorio extends JpaRepository<PagoEntidad, Long> {

    /**
     * {@return el pago con esa clave, o vacío}
     *
     * @param claveIdempotencia clave de la solicitud
     */
    Optional<PagoEntidad> findByClaveIdempotencia(String claveIdempotencia);

    /**
     * {@return el pago del cobro, o vacío}
     *
     * @param cobroId cobro
     */
    Optional<PagoEntidad> findByCobroId(Long cobroId);
}
