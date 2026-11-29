package co.edu.uam.parqueadero.dominio.excepciones;

/** Incumplimiento de una regla de negocio de tarifas (HTTP 422 via ManejadorErrores). */
public class TarifaInvalidaException extends ExcepcionDeDominio {
    public TarifaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
