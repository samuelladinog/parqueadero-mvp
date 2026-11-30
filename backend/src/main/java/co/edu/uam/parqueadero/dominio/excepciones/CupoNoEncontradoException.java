package co.edu.uam.parqueadero.dominio.excepciones;

/** El cupo buscado no existe. */
public class CupoNoEncontradoException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param cupoId identificador buscado
     */
    public CupoNoEncontradoException(Long cupoId) {
        super("Cupo no encontrado: " + cupoId);
    }
}