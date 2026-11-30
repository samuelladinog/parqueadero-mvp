package co.edu.uam.parqueadero.dominio.cobro;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago de un cobro (F-04). Hay uno solo por cobro y por clave de idempotencia.
 * Deja un pase vigente hasta el fin del día operativo del cobro (RN-03).
 */
public record Pago(Long id, Long cobroId, BigDecimal valor, MedioPago medio, String claveIdempotencia,
                   LocalDateTime fechaPago, LocalDateTime paseValidoHasta) {

    public static Pago enEfectivo(Cobro cobro, String claveIdempotencia, LocalDateTime ahora) {
        return new Pago(null, cobro.id(), cobro.valor(), MedioPago.EFECTIVO, claveIdempotencia, ahora,
                DiaOperativo.fin(cobro.diaOperativo()));
    }

    public Pago conId(Long nuevoId) {
        return new Pago(nuevoId, cobroId, valor, medio, claveIdempotencia, fechaPago, paseValidoHasta);
    }

    /** Clave por defecto: un cobro solo admite un pago, así que dos intentos sin clave son el mismo pago. */
    public static String claveParaCobro(Long cobroId) {
        return "COBRO-" + cobroId;
    }
}
