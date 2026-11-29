package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;

import java.time.LocalDate;
import java.util.Optional;

public interface RepositorioCobros {

    Optional<Cobro> buscar(Placa placa, Long sedeId, LocalDate diaOperativo);

    Optional<Cobro> buscarPorId(Long id);

    /** Crea el cobro o actualiza su estado; devuelve el cobro con su id. */
    Cobro guardar(Cobro cobro);
}
