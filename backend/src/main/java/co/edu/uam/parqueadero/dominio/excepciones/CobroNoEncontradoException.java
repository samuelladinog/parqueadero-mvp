package co.edu.uam.parqueadero.dominio.excepciones;

/** El cobro no existe o pertenece a otra sede. */
public class CobroNoEncontradoException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param cobroId identificador buscado
     */
    public CobroNoEncontradoException(Long cobroId) {
        super("No existe el cobro " + cobroId + " en esta sede");
    }
}
