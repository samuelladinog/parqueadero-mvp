package co.edu.uam.parqueadero.dominio.clasificacion;

import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

/**
 * Estrategia (patrón Strategy) que reconoce un tipo de vehículo por el formato de su placa.
 * Para soportar un tipo nuevo se agrega otra implementación; el clasificador no cambia (principio abierto/cerrado).
 */
public interface ReglaClasificacion {

    /**
     * Indica si la placa tiene el formato de este tipo de vehículo.
     *
     * @param placa placa normalizada
     * @return {@code true} si la regla la reconoce
     */
    boolean aplicaA(Placa placa);

    /**
     * Tipo de vehículo que reconoce esta regla.
     *
     * @return carro o moto
     */
    TipoVehiculo tipo();
}
