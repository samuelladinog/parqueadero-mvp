package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

/** Repositorio Spring Data de la tabla {@code cobro}. */
interface CobroJpaRepositorio extends JpaRepository<CobroEntidad, Long> {

    /**
     * {@return el cobro de ese día, o vacío}
     *
     * @param placa placa
     * @param sedeId sede
     * @param diaOperativo día operativo
     */
    Optional<CobroEntidad> findByPlacaAndSedeIdAndDiaOperativo(String placa, Long sedeId, LocalDate diaOperativo);

    /**
     * {@return el cobro más reciente en ese estado, o vacío}
     *
     * @param placa placa
     * @param sedeId sede
     * @param estado estado buscado
     */
    Optional<CobroEntidad> findFirstByPlacaAndSedeIdAndEstadoOrderByDiaOperativoDesc(
            String placa, Long sedeId, String estado);
}
