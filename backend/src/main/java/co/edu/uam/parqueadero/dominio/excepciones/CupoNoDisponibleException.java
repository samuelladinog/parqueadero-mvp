package co.edu.uam.parqueadero.dominio.excepciones;

public class CupoNoDisponibleException extends ExcepcionDeDominio {

    public CupoNoDisponibleException() {
        super("El cupo no está disponible");
    }
}