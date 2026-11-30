package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.Sede;

import java.util.Optional;

/** Puerto de lectura de las sedes. */
public interface RepositorioSedes {

    /**
     * {@return la sede, o vacío si no existe}
     *
     * @param id identificador de la sede
     */
    Optional<Sede> buscarPorId(Long id);
}
