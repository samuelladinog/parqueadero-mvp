package co.edu.uam.parqueadero.dominio.modelo;

import co.edu.uam.parqueadero.dominio.excepciones.LecturaInvalidaException;

/**
 * Lo que entrega un lector de placas: el texto leído, la confianza (0 a 100), si fue validado por el operador
 * y una observación para auditar las acciones manuales.
 * El texto llega sin normalizar; la normalización ocurre al convertirlo en {@link Placa}.
 *
 * @param textoLeido placa sin normalizar
 * @param confianza confianza de la lectura (0 a 100)
 * @param manual si el operador digitó o validó la placa
 * @param observacion rastro de la acción manual, o null
 */
public record LecturaPlaca(String textoLeido, double confianza, boolean manual, String observacion) {

    /** Confianza de una placa digitada o validada por el operador. */
    public static final double CONFIANZA_MAXIMA = 100.0;

    /** Valida que la confianza esté entre 0 y 100. */
    public LecturaPlaca {
        if (Double.isNaN(confianza) || confianza < 0 || confianza > CONFIANZA_MAXIMA) {
            throw new LecturaInvalidaException("La confianza debe estar entre 0 y 100, llegó " + confianza);
        }
    }

    /**
     * Lectura automática de la cámara.
     *
     * @param textoLeido placa tal como la leyó la cámara
     * @param confianza confianza de la lectura (0 a 100)
     * @return la lectura
     */
    public static LecturaPlaca automatica(String textoLeido, double confianza) {
        return new LecturaPlaca(textoLeido, confianza, false, null);
    }

    /**
     * Placa digitada por el operador sin lectura previa de la cámara: la confianza es total.
     *
     * @param textoLeido placa digitada
     * @return la lectura manual
     */
    public static LecturaPlaca manual(String textoLeido) {
        return new LecturaPlaca(textoLeido, CONFIANZA_MAXIMA, true, "Placa digitada por el operador");
    }

    /**
     *
     * El operador revisó una lectura dudosa (HU-03): confirma la placa leída o la corrige.
     * Se conserva la confianza original de la cámara para la auditoría.
     *
     * @param placaLeida placa que leyó la cámara
     * @param placaConfirmada placa que confirmó o corrigió el operador
     * @param confianzaOriginal confianza original de la lectura (0 a 100)
     * @return la lectura marcada como manual, con su observación
     */
    public static LecturaPlaca validadaPorOperador(String placaLeida, String placaConfirmada, double confianzaOriginal) {
        String leida = Placa.normalizar(placaLeida);
        String confirmada = Placa.normalizar(placaConfirmada);
        String observacion = leida.equals(confirmada)
                ? "Lectura confirmada por el operador"
                : "Lectura corregida por el operador: la cámara leyó " + (leida.isEmpty() ? "(vacío)" : leida);
        return new LecturaPlaca(placaConfirmada, confianzaOriginal, true, observacion);
    }
}
