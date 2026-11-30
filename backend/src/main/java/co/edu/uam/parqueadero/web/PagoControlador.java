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

    public PagoControlador(RegistrarPagoServicio registrarPago) {
        this.registrarPago = registrarPago;
    }

    @PostMapping
    public ResponseEntity<PagoRespuesta> pagar(@PathVariable Long sedeId, @PathVariable Long cobroId,
                                               @RequestBody(required = false) PagoSolicitud solicitud) {
        String clave = solicitud == null ? null : solicitud.claveIdempotencia();
        var resultado = registrarPago.pagarEnEfectivo(sedeId, cobroId, clave);
        var respuesta = PagoRespuesta.desde(resultado.pago(), !resultado.nuevo());
        return ResponseEntity.status(resultado.nuevo() ? HttpStatus.CREATED : HttpStatus.OK).body(respuesta);
    }

    public record PagoSolicitud(String claveIdempotencia) {
    }

    public record PagoRespuesta(Long id, Long cobroId, BigDecimal valor, String medio, LocalDateTime fechaPago,
                                LocalDateTime paseValidoHasta, boolean yaPagado, String mensaje) {

        static PagoRespuesta desde(Pago pago, boolean yaPagado) {
            return new PagoRespuesta(pago.id(), pago.cobroId(), pago.valor(), pago.medio().name(), pago.fechaPago(),
                    pago.paseValidoHasta(), yaPagado,
                    yaPagado ? "El cobro ya estaba pagado; no se registró un pago nuevo" : "Pago registrado");
        }
    }
}
