package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Repositorio Spring Data de la tabla {@code evento_acceso}. */
interface EventoAccesoJpaRepositorio extends JpaRepository<EventoAccesoEntidad, Long> {

    /**
     * {@return el último evento de la placa en la sede, o vacío}
     *
     * @param placa placa
     * @param sedeId sede
     */
    Optional<EventoAccesoEntidad> findFirstByPlacaAndSedeIdOrderByFechaHoraDescIdDesc(String placa, Long sedeId);
}
