package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementa los puertos {@link RepositorioEventos} y {@link ConsultaEventos} con Spring Data JPA.
 */
@Repository
public class RepositorioEventosJpa implements RepositorioEventos, ConsultaEventos {

    private final EventoAccesoJpaRepositorio jpa;

    public RepositorioEventosJpa(EventoAccesoJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public EventoAcceso guardar(EventoAcceso evento) {
        return jpa.save(EventoAccesoEntidad.desde(evento)).aDominio();
    }

    @Override
    public Optional<EventoAcceso> ultimoEvento(Placa placa, Long sedeId) {
        return jpa.findFirstByPlacaAndSedeIdOrderByFechaHoraDescIdDesc(placa.valor(), sedeId)
                .map(EventoAccesoEntidad::aDominio);
    }
}
