package co.edu.uam.parqueadero.dominio.excepciones;

import co.edu.uam.parqueadero.dominio.modelo.Placa;

/**
 * La lectura automática no alcanzó el umbral de confianza de la sede: el ingreso no se registra
 * y el operador debe validar o digitar la placa (HU-03).
 */
public class LecturaDudosaException extends ExcepcionDeDominio {

    /** Placa que leyó la cámara. */
    private final Placa placaLeida;
    /** Confianza de la lectura (0 a 100). */
    private final double confianza;

    /**
     * Crea la excepción.
     *
     * @param placaLeida placa que leyó la cámara
     * @param confianza confianza de la lectura (0 a 100)
     * @param umbral umbral de la sede (0 a 100)
     */
    public LecturaDudosaException(Placa placaLeida, double confianza, double umbral) {
        super("La lectura de la placa " + placaLeida + " tiene confianza " + confianza
                + ", menor al umbral " + umbral + ": el operador debe validarla");
        this.placaLeida = placaLeida;
        this.confianza = confianza;
    }

    /** {@return placa que leyó la cámara} */
    public Placa placaLeida() {
        return placaLeida;
    }

    /** {@return confianza de la lectura (0 a 100)} */
    public double confianza() {
        return confianza;
    }
}
