package co.edu.uam.parqueadero.dominio.excepciones;

public class TransicionCobroInvalidaException extends ExcepcionDeDominio {

    public TransicionCobroInvalidaException(String estadoActual, String accion) {
        super("No se puede " + accion + " un cobro en estado " + estadoActual);
    }
}
