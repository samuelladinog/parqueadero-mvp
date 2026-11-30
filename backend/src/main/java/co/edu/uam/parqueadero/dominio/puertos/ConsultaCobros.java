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

    /**
     * Busca el cobro de una placa en un día operativo.
     *
     * @param placa placa
     * @param sedeId sede
     * @param diaOperativo día operativo
     * @return el cobro, o vacío si no tiene
     */
    Optional<Cobro> buscar(Placa placa, Long sedeId, LocalDate diaOperativo);

    /**
     * Cobro PENDIENTE más reciente de la placa en la sede, de cualquier día (un carro que pasó la noche).
     *
     * @param placa placa
     * @param sedeId sede
     * @return el cobro pendiente, o vacío si no debe nada
     */
    Optional<Cobro> buscarPendienteMasReciente(Placa placa, Long sedeId);
}
