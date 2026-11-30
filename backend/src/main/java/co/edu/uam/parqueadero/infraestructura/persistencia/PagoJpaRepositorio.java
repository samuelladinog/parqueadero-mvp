package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface PagoJpaRepositorio extends JpaRepository<PagoEntidad, Long> {

    Optional<PagoEntidad> findByClaveIdempotencia(String claveIdempotencia);

    Optional<PagoEntidad> findByCobroId(Long cobroId);
}
