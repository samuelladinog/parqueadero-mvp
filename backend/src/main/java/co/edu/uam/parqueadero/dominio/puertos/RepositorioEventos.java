package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;

/** Puerto de escritura de los eventos de acceso. */
public interface RepositorioEventos {

    /**
     * Guarda el evento y lo devuelve con su id asignado.
     *
     * @param evento evento a guardar
     * @return lo guardado, con su id
     */
    EventoAcceso guardar(EventoAcceso evento);
}
