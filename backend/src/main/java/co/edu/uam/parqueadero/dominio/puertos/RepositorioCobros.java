package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;

import java.util.Optional;

/**
 * Lectura y escritura de cobros. Quien solo necesita consultar depende de {@link ConsultaCobros}.
 */
public interface RepositorioCobros extends ConsultaCobros {

    /**
     * {@return el cobro, o vacío si no existe}
     *
     * @param id identificador del cobro
     */
    Optional<Cobro> buscarPorId(Long id);

    /**
     * Crea el cobro o actualiza su estado; devuelve el cobro con su id.
     *
     * @param cobro cobro
     * @return lo guardado, con su id
     */
    Cobro guardar(Cobro cobro);
}
