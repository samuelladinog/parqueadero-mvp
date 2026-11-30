package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementa el puerto de solo lectura {@link ConsultaEventos}. Va separado de {@link RepositorioEventosJpa}
 * para que cada puerto tenga su propio adaptador (ISP) y se pueda reemplazar uno sin afectar al otro.
 */
@Repository
public class ConsultaEventosJpa implements ConsultaEventos {

    private final EventoAccesoJpaRepositorio jpa;

    /**
     * Crea el adaptador.
     *
     * @param jpa repositorio Spring Data de eventos
     */
    public ConsultaEventosJpa(EventoAccesoJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<EventoAcceso> ultimoEvento(Placa placa, Long sedeId) {
        return jpa.findFirstByPlacaAndSedeIdOrderByFechaHoraDescIdDesc(placa.valor(), sedeId)
                .map(EventoAccesoEntidad::aDominio);
    }
}
