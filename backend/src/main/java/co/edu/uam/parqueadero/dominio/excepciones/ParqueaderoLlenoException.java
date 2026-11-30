package co.edu.uam.parqueadero.dominio.excepciones;

import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

/** No hay cupos para el tipo de vehículo: la barrera no abre y se muestra "LLENO" (F-07). */
public class ParqueaderoLlenoException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param tipoVehiculo tipo de vehículo sin cupo
     */
    public ParqueaderoLlenoException(TipoVehiculo tipoVehiculo) {
        super("LLENO: No hay cupos disponibles para " + tipoVehiculo);
    }
}