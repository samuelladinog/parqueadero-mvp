package co.edu.uam.parqueadero.dominio.excepciones;

/** La placa está vacía o no tiene un formato colombiano válido. */
public class PlacaInvalidaException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación del problema
     */
    public PlacaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
