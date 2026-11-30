package co.edu.uam.parqueadero.dominio.excepciones;

import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

import java.time.LocalTime;

public class TarifaNoConfiguradaException extends ExcepcionDeDominio {

    public TarifaNoConfiguradaException(TipoVehiculo tipo, LocalTime hora) {
        super("No hay una tarifa activa para " + tipo + " a las " + hora.withNano(0)
                + "; el administrador debe configurarla");
    }
}
