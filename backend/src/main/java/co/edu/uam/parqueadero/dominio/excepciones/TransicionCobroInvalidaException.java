package co.edu.uam.parqueadero.dominio.excepciones;

/** El estado actual del cobro no permite la operación pedida (patrón State). */
public class TransicionCobroInvalidaException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param estadoActual estado del cobro
     * @param accion operación rechazada, por ejemplo "pagar"
     */
    public TransicionCobroInvalidaException(String estadoActual, String accion) {
        super("No se puede " + accion + " un cobro en estado " + estadoActual);
    }
}
