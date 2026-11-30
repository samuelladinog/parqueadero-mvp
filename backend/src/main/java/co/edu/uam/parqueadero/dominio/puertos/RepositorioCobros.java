package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;

import java.time.LocalDate;
import java.util.Optional;

public interface RepositorioCobros {

    Optional<Cobro> buscar(Placa placa, Long sedeId, LocalDate diaOperativo);

    Optional<Cobro> buscarPorId(Long id);

    /**
     * Busca el cobro y lo bloquea hasta el fin de la transacción, para que dos pagos simultáneos del mismo
     * cobro se atiendan uno después del otro.
     *
     * @param id identificador del cobro
     * @return el cobro bloqueado, o vacío si no existe
     */
    Optional<Cobro> bloquearPorId(Long id);

    /** Crea el cobro o actualiza su estado; devuelve el cobro con su id. */
    Cobro guardar(Cobro cobro);
}
