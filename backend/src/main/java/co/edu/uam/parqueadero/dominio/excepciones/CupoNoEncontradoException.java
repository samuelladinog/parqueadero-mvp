package co.edu.uam.parqueadero.dominio.excepciones;

public class CupoNoEncontradoException extends ExcepcionDeDominio {

    public CupoNoEncontradoException(Long cupoId) {
        super("Cupo no encontrado: " + cupoId);
    }
}