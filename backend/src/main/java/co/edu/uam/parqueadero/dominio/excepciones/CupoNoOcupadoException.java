package co.edu.uam.parqueadero.dominio.excepciones;

public class CupoNoOcupadoException extends ExcepcionDeDominio {

    public CupoNoOcupadoException() {
        super("El cupo no está ocupado");
    }
}