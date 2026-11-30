package co.edu.uam.parqueadero.dominio.excepciones;

public class CobroNoEncontradoException extends ExcepcionDeDominio {

    public CobroNoEncontradoException(Long cobroId) {
        super("No existe el cobro " + cobroId + " en esta sede");
    }
}
