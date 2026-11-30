package co.edu.uam.parqueadero.dominio.excepciones;

/** Se intentó ocupar un cupo que no está disponible. */
public class CupoNoDisponibleException extends ExcepcionDeDominio {

    /** Crea la excepción con su mensaje. */
    public CupoNoDisponibleException() {
        super("El cupo no está disponible");
    }
}