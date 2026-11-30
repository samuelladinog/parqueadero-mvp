package co.edu.uam.parqueadero.dominio.cobro;

import co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias del cobro: día operativo y transiciones del patrón State. */
class CobroTest {

    private static Cobro pendiente() {
        return Cobro.pendiente(Placa.de("ABC123"), 1L, 1L, new BigDecimal("10000"), LocalDateTime.of(2026, 11, 26, 10, 0));
    }

    @Test
    @DisplayName("State: Pendiente → Pagado → Vencido")
    void cicloPagadoYVencido() {
        Cobro cobro = pendiente();
        assertThat(cobro.permiteSalida()).isFalse();

        cobro.pagar();
        assertThat(cobro.estado()).isSameAs(EstadoCobro.PAGADO);
        assertThat(cobro.permiteSalida()).isTrue();

        cobro.vencer();
        assertThat(cobro.estado()).isSameAs(EstadoCobro.VENCIDO);
    }

    @Test
    @DisplayName("State: Pendiente → Anulado, y un cobro anulado no bloquea la salida")
    void cicloAnulado() {
        Cobro cobro = pendiente();
        cobro.anular();

        assertThat(cobro.estado()).isSameAs(EstadoCobro.ANULADO);
        assertThat(cobro.permiteSalida()).isTrue();
    }

    @Test
    @DisplayName("Un cobro pagado no se puede pagar otra vez ni anular")
    void pagadoRechazaTransicionesInvalidas() {
        Cobro cobro = pendiente();
        cobro.pagar();

        assertThatThrownBy(cobro::pagar).isInstanceOf(TransicionCobroInvalidaException.class)
                .hasMessage("No se puede pagar un cobro en estado PAGADO");
        assertThatThrownBy(cobro::anular).isInstanceOf(TransicionCobroInvalidaException.class);
    }

    @Test
    @DisplayName("Un cobro pendiente no puede vencer sin haberse pagado; los estados finales no cambian")
    void otrasTransicionesInvalidas() {
        Cobro cobro = pendiente();
        assertThatThrownBy(cobro::vencer).isInstanceOf(TransicionCobroInvalidaException.class);

        cobro.anular();
        assertThatThrownBy(cobro::pagar).isInstanceOf(TransicionCobroInvalidaException.class)
                .hasMessage("No se puede pagar un cobro en estado ANULADO");
    }

    @ParameterizedTest
    @CsvSource({"PENDIENTE", "PAGADO", "VENCIDO", "ANULADO"})
    @DisplayName("El nombre guardado en la base de datos se traduce al mismo estado")
    void traduceElNombreGuardado(String nombre) {
        assertThat(EstadoCobro.desdeNombre(nombre).nombre()).isEqualTo(nombre);
    }

    @ParameterizedTest
    @CsvSource({
            "2026-11-26T10:00, 2026-11-26",
            "2026-11-26T06:00, 2026-11-26",
            "2026-11-27T05:59, 2026-11-26",
            "2026-11-27T03:00, 2026-11-26",
            "2026-11-26T23:59, 2026-11-26"
    })
    @DisplayName("S-02: el día operativo va de 06:00 a 05:59")
    void diaOperativo(LocalDateTime momento, LocalDate esperado) {
        assertThat(DiaOperativo.de(momento)).isEqualTo(esperado);
    }

    @Test
    @DisplayName("El pase del día vence a las 05:59:59 del día siguiente")
    void finDelDiaOperativo() {
        assertThat(DiaOperativo.fin(LocalDate.of(2026, 11, 26))).isEqualTo(LocalDateTime.of(2026, 11, 27, 5, 59, 59));
    }
}
