package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

interface CobroJpaRepositorio extends JpaRepository<CobroEntidad, Long> {

    Optional<CobroEntidad> findByPlacaAndSedeIdAndDiaOperativo(String placa, Long sedeId, LocalDate diaOperativo);

    Optional<CobroEntidad> findFirstByPlacaAndSedeIdAndEstadoOrderByDiaOperativoDesc(
            String placa, Long sedeId, String estado);
}
