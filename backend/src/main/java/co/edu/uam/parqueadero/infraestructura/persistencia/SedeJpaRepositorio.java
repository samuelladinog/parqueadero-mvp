package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data de la tabla {@code sede}. */
interface SedeJpaRepositorio extends JpaRepository<SedeEntidad, Long> {
}
