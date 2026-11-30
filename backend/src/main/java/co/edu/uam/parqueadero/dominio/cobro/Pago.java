package co.edu.uam.parqueadero.dominio.cobro;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago de un cobro (F-04). Hay uno solo por cobro y por clave de idempotencia.
 * Deja un pase vigente hasta el fin del día operativo del cobro (RN-03).
 *
 * @param id identificador, o null si aún no se guarda
 * @param cobroId cobro pagado
 * @param valor valor pagado
 * @param medio medio de pago
 * @param claveIdempotencia clave única de la solicitud de pago
 * @param fechaPago momento del pago
 * @param paseValidoHasta fin del pase (05:59:59 del día siguiente)
 */
public record Pago(Long id, Long cobroId, BigDecimal valor, MedioPago medio, String claveIdempotencia,
                   LocalDateTime fechaPago, LocalDateTime paseValidoHasta) {

    /**
     * Crea el pago en efectivo de un cobro, con pase vigente hasta el fin del día operativo (RN-03).
     *
     * @param cobro cobro que se paga
     * @param claveIdempotencia clave que identifica la solicitud de pago
     * @param ahora momento del pago
     * @return el pago sin id
     */
    public static Pago enEfectivo(Cobro cobro, String claveIdempotencia, LocalDateTime ahora) {
        return new Pago(null, cobro.id(), cobro.valor(), MedioPago.EFECTIVO, claveIdempotencia, ahora,
                DiaOperativo.fin(cobro.diaOperativo()));
    }

    /**
     * Copia del pago con el id que asignó la persistencia.
     *
     * @param nuevoId identificador asignado
     * @return el pago con id
     */
    public Pago conId(Long nuevoId) {
        return new Pago(nuevoId, cobroId, valor, medio, claveIdempotencia, fechaPago, paseValidoHasta);
    }

    /**
     * Clave por defecto: un cobro solo admite un pago, así que dos intentos sin clave son el mismo pago.
     *
     * @param cobroId identificador del cobro
     * @return la clave por defecto del cobro
     */
    public static String claveParaCobro(Long cobroId) {
        return "COBRO-" + cobroId;
    }
}
