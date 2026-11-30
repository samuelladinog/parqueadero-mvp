package co.edu.uam.parqueadero.dominio.excepciones;

import co.edu.uam.parqueadero.dominio.modelo.Placa;

/** Ninguna regla reconoce el formato de la placa como carro o moto. */
public class VehiculoNoClasificableException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param placa placa que no se pudo clasificar
     */
    public VehiculoNoClasificableException(Placa placa) {
        super("Formato de placa inválido: " + placa.valor() + " no corresponde a un carro ni a una moto");
    }
}
