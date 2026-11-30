package co.edu.uam.parqueadero.dominio.excepciones;

/** La sede indicada no existe. */
public class SedeNoEncontradaException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param sedeId identificador buscado
     */
    public SedeNoEncontradaException(Long sedeId) {
        super("No existe la sede " + sedeId);
    }
}
