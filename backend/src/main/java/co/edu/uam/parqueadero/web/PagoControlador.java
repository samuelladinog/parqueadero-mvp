package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
import co.edu.uam.parqueadero.dominio.cobro.Pago;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Caja (F-04): registra el pago en efectivo de un cobro.
 * 201 si se registró el pago; 200 con {@code yaPagado: true} si el cobro ya estaba pagado (idempotente).
 */
@RestController
@RequestMapping("/api/sedes/{sedeId}/cobros/{cobroId}/pago")
public class PagoControlador {

    private final RegistrarPagoServicio registrarPago;

    /**
     * Crea el controlador.
     *
     * @param registrarPago caso de uso de pago
     */
    public PagoControlador(RegistrarPagoServicio registrarPago) {
        this.registrarPago = registrarPago;
    }

    /**
     * Registra el pago en efectivo de un cobro.
     *
     * @param sedeId sede
     * @param cobroId cobro a pagar
     * @param solicitud clave de idempotencia (opcional)
     * @return 201 si es un pago nuevo, 200 si el cobro ya estaba pagado
     */
    @PostMapping
    public ResponseEntity<PagoRespuesta> pagar(@PathVariable Long sedeId, @PathVariable Long cobroId,
                                               @RequestBody(required = false) PagoSolicitud solicitud) {
        String clave = solicitud == null ? null : solicitud.claveIdempotencia();
        var resultado = registrarPago.pagarEnEfectivo(sedeId, cobroId, clave);
        var respuesta = PagoRespuesta.desde(resultado.pago(), !resultado.nuevo());
        return ResponseEntity.status(resultado.nuevo() ? HttpStatus.CREATED : HttpStatus.OK).body(respuesta);
    }

    /**
     * Cuerpo opcional del pago.
     *
     * @param claveIdempotencia clave única del intento de pago
     */
    public record PagoSolicitud(String claveIdempotencia) {
    }

    /**
     * Pago registrado.
     *
     * @param id identificador
     * @param cobroId cobro pagado
     * @param valor valor pagado
     * @param medio medio de pago
     * @param fechaPago momento del pago
     * @param paseValidoHasta fin del pase (fin del día operativo)
     * @param yaPagado si el cobro ya estaba pagado
     * @param mensaje texto para la interfaz
     */
    public record PagoRespuesta(Long id, Long cobroId, BigDecimal valor, String medio, LocalDateTime fechaPago,
                                LocalDateTime paseValidoHasta, boolean yaPagado, String mensaje) {

        /**
         * Convierte el pago del dominio.
         *
         * @param pago pago del dominio
         * @param yaPagado si el cobro ya estaba pagado
         * @return la respuesta
         */
        static PagoRespuesta desde(Pago pago, boolean yaPagado) {
            return new PagoRespuesta(pago.id(), pago.cobroId(), pago.valor(), pago.medio().name(), pago.fechaPago(),
                    pago.paseValidoHasta(), yaPagado,
                    yaPagado ? "El cobro ya estaba pagado; no se registró un pago nuevo" : "Pago registrado");
        }
    }
}
