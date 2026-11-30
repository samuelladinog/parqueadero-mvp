package co.edu.uam.parqueadero.dominio.excepciones;

/** La clave de idempotencia ya se usó para pagar otro cobro: no se puede reutilizar en una operación distinta. */
public class ClaveIdempotenciaEnUsoException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param clave clave de idempotencia repetida
     * @param cobroPagado cobro que ya se pagó con esa clave
     */
    public ClaveIdempotenciaEnUsoException(String clave, Long cobroPagado) {
        super("La clave de idempotencia " + clave + " ya se usó para pagar el cobro " + cobroPagado);
    }
}
