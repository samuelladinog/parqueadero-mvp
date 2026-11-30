package co.edu.uam.parqueadero.dominio.excepciones;

import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

import java.time.LocalTime;

/** No hay tarifa activa para el tipo de vehículo a esa hora, así que no se puede generar el cobro. */
public class TarifaNoConfiguradaException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param tipo tipo de vehículo
     * @param hora hora del ingreso
     */
    public TarifaNoConfiguradaException(TipoVehiculo tipo, LocalTime hora) {
        super("No hay una tarifa activa para " + tipo + " a las " + hora.withNano(0)
                + "; el administrador debe configurarla");
    }
}
