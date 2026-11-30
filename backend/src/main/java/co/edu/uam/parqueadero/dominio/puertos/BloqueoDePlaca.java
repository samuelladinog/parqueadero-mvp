package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.Placa;

/**
 * Serializa las operaciones sobre una misma placa en una sede: mientras una transacción tiene el bloqueo,
 * otro ingreso o salida de esa placa espera. Evita que dos lecturas simultáneas de la misma moto ocupen
 * dos cupos (no hay cobro que lo impida, porque la moto paga $0).
 */
public interface BloqueoDePlaca {

    /**
     * Toma el bloqueo de la placa hasta el fin de la transacción actual.
     *
     * @param sedeId sede del carril
     * @param placa placa normalizada
     */
    void bloquear(Long sedeId, Placa placa);
}
