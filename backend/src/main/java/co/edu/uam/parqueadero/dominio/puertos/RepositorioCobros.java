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
     * Busca el cobro y lo bloquea hasta el fin de la transacción, para que dos pagos simultáneos del mismo
     * cobro se atiendan uno después del otro.
     *
     * @param id identificador del cobro
     * @return el cobro bloqueado, o vacío si no existe
     */
    Optional<Cobro> bloquearPorId(Long id);

    /**
     * Crea el cobro o actualiza su estado; devuelve el cobro con su id.
     *
     * @param cobro cobro
     * @return lo guardado, con su id
     */
    Cobro guardar(Cobro cobro);
}
