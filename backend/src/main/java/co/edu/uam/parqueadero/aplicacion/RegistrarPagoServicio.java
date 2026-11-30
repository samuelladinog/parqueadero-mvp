package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.cobro.Pago;
import co.edu.uam.parqueadero.dominio.excepciones.ClaveIdempotenciaEnUsoException;
import co.edu.uam.parqueadero.dominio.excepciones.CobroNoEncontradoException;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCobros;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioPagos;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Caso de uso F-04: registrar el pago en efectivo de un cobro desde la caja.
 * <ul>
 *     <li>El cobro pasa de PENDIENTE a PAGADO; el estado (patrón State) rechaza pagar un cobro anulado o vencido.</li>
 *     <li>Idempotente: repetir la solicitud (misma clave) o pagar un cobro ya pagado devuelve el pago existente.</li>
 *     <li>RN-03: el pago deja un pase vigente hasta el fin del día operativo.</li>
 *     <li>Concurrencia: el cobro se bloquea al leerlo, así que dos pagos simultáneos se atienden en orden y el
 *         segundo recibe el pago del primero, sin error.</li>
 * </ul>
 */
public class RegistrarPagoServicio {

    private final RepositorioCobros cobros;
    private final RepositorioPagos pagos;
    private final Clock reloj;

    /**
     * Crea el caso de uso de pago.
     *
     * @param cobros puerto de cobros
     * @param pagos puerto de pagos
     * @param reloj reloj para la fecha del pago y el fin del pase
     */
    public RegistrarPagoServicio(RepositorioCobros cobros, RepositorioPagos pagos, Clock reloj) {
        this.cobros = cobros;
        this.pagos = pagos;
        this.reloj = reloj;
    }

    /**
     * Registra el pago en efectivo de un cobro. Es idempotente: repetir la misma clave, o pagar un cobro ya pagado,
     * devuelve el pago existente sin crear otro.
     *
     * @param sedeId identificador de la sede
     * @param cobroId identificador del cobro
     * @param claveIdempotencia la que envía la caja; si es nula se usa una por cobro
     * @return el pago y si es nuevo
     */
    @Transactional
    public Resultado pagarEnEfectivo(Long sedeId, Long cobroId, String claveIdempotencia) {
        String clave = claveIdempotencia == null || claveIdempotencia.isBlank()
                ? Pago.claveParaCobro(cobroId) : claveIdempotencia.trim();

        // Primero el cobro, bloqueado y de esta sede: así ningún recibo se entrega a otra sede y los pagos
        // simultáneos del mismo cobro esperan su turno.
        Cobro cobro = cobros.bloquearPorId(cobroId)
                .filter(c -> c.sedeId().equals(sedeId))
                .orElseThrow(() -> new CobroNoEncontradoException(cobroId));

        Optional<Pago> mismaSolicitud = pagos.buscarPorClave(clave);
        if (mismaSolicitud.isPresent()) {
            // La misma clave solo repite la MISMA operación; con otro cobro es un error del cliente.
            if (!mismaSolicitud.get().cobroId().equals(cobroId)) {
                throw new ClaveIdempotenciaEnUsoException(clave, mismaSolicitud.get().cobroId());
            }
            return new Resultado(mismaSolicitud.get(), false);
        }

        Optional<Pago> yaPagado = pagos.buscarPorCobro(cobroId);
        if (yaPagado.isPresent()) {
            return new Resultado(yaPagado.get(), false);
        }

        cobro.pagar();
        cobros.guardar(cobro);
        Pago pago = pagos.guardar(Pago.enEfectivo(cobro, clave, LocalDateTime.now(reloj)));
        return new Resultado(pago, true);
    }

    /**
     * Resultado del pago.
     *
     * @param pago pago registrado, o el que ya existía
     * @param nuevo false cuando el cobro ya estaba pagado y no se registró nada
     */
    public record Resultado(Pago pago, boolean nuevo) {
    }
}
