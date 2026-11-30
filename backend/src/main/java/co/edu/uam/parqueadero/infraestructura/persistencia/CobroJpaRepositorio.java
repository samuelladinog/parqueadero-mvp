package co.edu.uam.parqueadero.infraestructura.persistencia;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

/** Repositorio Spring Data de la tabla {@code cobro}. */
interface CobroJpaRepositorio extends JpaRepository<CobroEntidad, Long> {

    /**
     * Lee el cobro con {@code SELECT ... FOR UPDATE}: otra transacción que lo pida espera a que esta termine.
     *
     * @param id identificador del cobro
     * @return el cobro, o vacío
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CobroEntidad c where c.id = :id")
    Optional<CobroEntidad> bloquearPorId(@Param("id") Long id);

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
