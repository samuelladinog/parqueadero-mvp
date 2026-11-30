package co.edu.uam.parqueadero.dominio.excepciones;

/** Incumplimiento de una regla de negocio de tarifas (HTTP 422 via ManejadorErrores). */
public class TarifaInvalidaException extends ExcepcionDeDominio {
    /**
     * Crea la excepción.
     *
     * @param mensaje regla de tarifas que se incumple
     */
    public TarifaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
