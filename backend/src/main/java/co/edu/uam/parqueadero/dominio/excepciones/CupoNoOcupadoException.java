package co.edu.uam.parqueadero.dominio.excepciones;

/** Se intentó liberar un cupo que no estaba ocupado. */
public class CupoNoOcupadoException extends ExcepcionDeDominio {

    /** Crea la excepción con su mensaje. */
    public CupoNoOcupadoException() {
        super("El cupo no está ocupado");
    }
}