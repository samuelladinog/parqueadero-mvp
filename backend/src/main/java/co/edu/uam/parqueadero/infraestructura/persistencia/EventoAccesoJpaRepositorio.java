package co.edu.uam.parqueadero.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface EventoAccesoJpaRepositorio extends JpaRepository<EventoAccesoEntidad, Long> {

    Optional<EventoAccesoEntidad> findFirstByPlacaAndSedeIdOrderByFechaHoraDescIdDesc(String placa, Long sedeId);
}
