package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas unitarias de la consulta del cobro que atiende la caja (HU-08 y RN-06). */
class ConsultarCobroServicioTest {

    // 26 de noviembre de 2026, 14:00 en Bogotá
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-26T19:00:00Z"), ZoneId.of("America/Bogota"));

    private final CobrosEnMemoria cobros = new CobrosEnMemoria();
    private final ConsultarCobroServicio consulta = new ConsultarCobroServicio(cobros, RELOJ);

    private Cobro cobro(LocalDateTime ingreso) {
        return cobros.guardar(Cobro.pendiente(Placa.de("ABC123"), 1L, 1L, new BigDecimal("8000"), ingreso));
    }

    @Test
    @DisplayName("La caja ve la deuda de ayer aunque la placa no tenga cobro hoy")
    void laCajaVeLaDeudaDeAyer() {
        Cobro deAyer = cobro(LocalDateTime.of(2026, 11, 25, 20, 0));

        assertThat(consulta.paraCaja(1L, "abc 123")).hasValueSatisfying(c -> assertThat(c.id()).isEqualTo(deAyer.id()));
        assertThat(consulta.delDia(1L, "ABC123")).isEmpty();
    }

    @Test
    @DisplayName("Sin deudas, la caja ve el cobro del día ya pagado")
    void sinDeudasVeElCobroDelDia() {
        Cobro deHoy = cobro(LocalDateTime.of(2026, 11, 26, 10, 0));
        deHoy.pagar();
        cobros.guardar(deHoy);

        assertThat(consulta.paraCaja(1L, "ABC123")).hasValueSatisfying(c -> assertThat(c.estado().nombre()).isEqualTo("PAGADO"));
    }

    @Test
    @DisplayName("Sin deudas ni cobro hoy no hay nada que cobrar")
    void sinNadaQueCobrar() {
        assertThat(consulta.paraCaja(1L, "XYZ98B")).isEmpty();
    }
}
