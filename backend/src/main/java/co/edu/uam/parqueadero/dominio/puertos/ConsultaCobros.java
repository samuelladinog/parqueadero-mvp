package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Lectura de cobros, separada de las operaciones de escritura (principio de segregación de interfaces):
 * el carril de salida solo consulta, así que depende únicamente de este puerto y no de guardar cobros
 * ni de la administración de tarifas.
 */
public interface ConsultaCobros {

    Optional<Cobro> buscar(Placa placa, Long sedeId, LocalDate diaOperativo);

    /** Cobro PENDIENTE más reciente de la placa en la sede, de cualquier día (un carro que pasó la noche). */
    Optional<Cobro> buscarPendienteMasReciente(Placa placa, Long sedeId);
}
