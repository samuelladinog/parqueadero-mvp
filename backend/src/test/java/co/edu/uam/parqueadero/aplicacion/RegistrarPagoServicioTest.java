package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.cobro.EstadoCobro;
import co.edu.uam.parqueadero.dominio.cobro.MedioPago;
import co.edu.uam.parqueadero.dominio.excepciones.ClaveIdempotenciaEnUsoException;
import co.edu.uam.parqueadero.dominio.excepciones.CobroNoEncontradoException;
import co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias de HU-08: pago en efectivo, pase vigente e idempotencia. */
class RegistrarPagoServicioTest {

    private static final Long SEDE = 1L;
    // 26 de noviembre de 2026, 11:00 en Bogotá
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-26T16:00:00Z"), ZoneId.of("America/Bogota"));

    private final CobrosEnMemoria cobros = new CobrosEnMemoria();
    private final PagosEnMemoria pagos = new PagosEnMemoria();
    private final RegistrarPagoServicio servicio = new RegistrarPagoServicio(cobros, pagos, RELOJ);

    private Cobro cobroPendiente() {
        return cobros.guardar(Cobro.pendiente(Placa.de("ABC123"), SEDE, 1L, new BigDecimal("10000"),
                LocalDateTime.of(2026, 11, 26, 10, 0)));
    }

    @Test
    @DisplayName("Éxito: pagar un cobro pendiente lo deja PAGADO con pase vigente hasta el fin del día operativo")
    void pagaUnCobroPendiente() {
        Cobro cobro = cobroPendiente();

        var resultado = servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-1-0001");

        assertThat(resultado.nuevo()).isTrue();
        assertThat(resultado.pago().valor()).isEqualByComparingTo("10000");
        assertThat(resultado.pago().medio()).isEqualTo(MedioPago.EFECTIVO);
        assertThat(resultado.pago().fechaPago()).isEqualTo(LocalDateTime.of(2026, 11, 26, 11, 0));
        assertThat(resultado.pago().paseValidoHasta()).isEqualTo(LocalDateTime.of(2026, 11, 27, 5, 59, 59));
        assertThat(cobros.buscarPorId(cobro.id()).orElseThrow().estado()).isSameAs(EstadoCobro.PAGADO);
    }

    @Test
    @DisplayName("Error: reutilizar la clave de un pago para otro cobro se rechaza y no paga el segundo cobro")
    void mismaClaveEnOtroCobroSeRechaza() {
        Cobro primero = cobroPendiente();
        Cobro otro = cobros.guardar(Cobro.pendiente(Placa.de("XYZ789"), SEDE, 1L, new BigDecimal("10000"),
                LocalDateTime.of(2026, 11, 26, 10, 30)));
        servicio.pagarEnEfectivo(SEDE, primero.id(), "caja-1-0001");

        assertThatThrownBy(() -> servicio.pagarEnEfectivo(SEDE, otro.id(), "caja-1-0001"))
                .isInstanceOf(ClaveIdempotenciaEnUsoException.class)
                .hasMessageContaining("ya se usó para pagar el cobro " + primero.id());
        assertThat(cobros.buscarPorId(otro.id()).orElseThrow().estado()).isSameAs(EstadoCobro.PENDIENTE);
        assertThat(pagos.guardados).hasSize(1);
    }

    @Test
    @DisplayName("Error: una clave válida usada desde otra sede no devuelve el recibo")
    void claveDesdeOtraSedeNoDevuelveElRecibo() {
        Cobro cobro = cobroPendiente();
        servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-1-0001");

        assertThatThrownBy(() -> servicio.pagarEnEfectivo(2L, cobro.id(), "caja-1-0001"))
                .isInstanceOf(CobroNoEncontradoException.class);
    }

    @Test
    @DisplayName("Idempotente: repetir la misma solicitud no crea un segundo pago")
    void mismaClaveNoDuplica() {
        Cobro cobro = cobroPendiente();

        var primero = servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-1-0001");
        var repetido = servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-1-0001");

        assertThat(repetido.nuevo()).isFalse();
        assertThat(repetido.pago()).isEqualTo(primero.pago());
        assertThat(pagos.guardados).hasSize(1);
    }

    @Test
    @DisplayName("Error: pagar de nuevo un cobro pagado no se duplica e informa que ya está pagado")
    void cobroYaPagadoNoSeDuplica() {
        Cobro cobro = cobroPendiente();
        servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-1-0001");

        var otroIntento = servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-2-0050");

        assertThat(otroIntento.nuevo()).isFalse();
        assertThat(pagos.guardados).hasSize(1);
    }

    @Test
    @DisplayName("Sin clave enviada se usa una por cobro, así dos clics seguidos tampoco duplican")
    void sinClaveTambienEsIdempotente() {
        Cobro cobro = cobroPendiente();

        servicio.pagarEnEfectivo(SEDE, cobro.id(), null);
        var segundo = servicio.pagarEnEfectivo(SEDE, cobro.id(), " ");

        assertThat(segundo.nuevo()).isFalse();
        assertThat(pagos.guardados).singleElement()
                .satisfies(p -> assertThat(p.claveIdempotencia()).isEqualTo("COBRO-" + cobro.id()));
    }

    @Test
    @DisplayName("No se puede pagar un cobro anulado (lo impide el estado del cobro)")
    void cobroAnuladoNoSePaga() {
        Cobro cobro = cobroPendiente();
        cobro.anular();
        cobros.guardar(cobro);

        assertThatThrownBy(() -> servicio.pagarEnEfectivo(SEDE, cobro.id(), "caja-1-0001"))
                .isInstanceOf(TransicionCobroInvalidaException.class)
                .hasMessage("No se puede pagar un cobro en estado ANULADO");
        assertThat(pagos.guardados).isEmpty();
    }

    @Test
    @DisplayName("No se puede pagar un cobro inexistente ni el de otra sede")
    void cobroInexistenteOMalaSede() {
        Cobro cobro = cobroPendiente();

        assertThatThrownBy(() -> servicio.pagarEnEfectivo(SEDE, 999L, null))
                .isInstanceOf(CobroNoEncontradoException.class);
        assertThatThrownBy(() -> servicio.pagarEnEfectivo(2L, cobro.id(), null))
                .isInstanceOf(CobroNoEncontradoException.class);
        assertThat(pagos.guardados).isEmpty();
    }
}
