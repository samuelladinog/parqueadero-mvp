package co.edu.uam.parqueadero.dominio.excepciones;

/** La lectura entregada por el lector no es válida (por ejemplo, una confianza fuera de rango). */
public class LecturaInvalidaException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación del problema
     */
    public LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
