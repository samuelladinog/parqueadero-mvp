package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.excepciones.TarifaNoConfiguradaException;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias de HU-07: RN-01 (moto a $0), RN-04 (tarifa del primer ingreso) y RN-05 (un cobro por día). */
class GenerarCobroServicioTest {

    private static final Long SEDE = 1L;
    private static final Placa CARRO = Placa.de("ABC123");
    private static final Placa MOTO = Placa.de("XYZ98B");

    private final CobrosEnMemoria cobros = new CobrosEnMemoria();
    private final GenerarCobroServicio servicio = new GenerarCobroServicio(TarifasEnMemoria.deDemo(SEDE), cobros);

    private static LocalDateTime el(int dia, int hora, int minuto) {
        return LocalDateTime.of(2026, 11, dia, hora, minuto);
    }

    @Test
    @DisplayName("Éxito: un carro que entra a las 10:00 queda con cobro PENDIENTE de tarifa diurna")
    void carroEnFranjaDiurna() {
        Cobro cobro = servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 10, 0)).orElseThrow();

        assertThat(cobro.estado().nombre()).isEqualTo("PENDIENTE");
        assertThat(cobro.valor()).isEqualByComparingTo("10000");
        assertThat(cobro.diaOperativo()).isEqualTo(LocalDate.of(2026, 11, 26));
    }

    @Test
    @DisplayName("RN-07: el cobro guarda la tarifa y el valor con que se calculó")
    void guardaLaTarifaUsada() {
        Cobro cobro = servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 20, 0)).orElseThrow();

        assertThat(cobro.tarifaId()).isEqualTo(TarifasEnMemoria.CARRO_NOCTURNA);
        assertThat(cobro.valor()).isEqualByComparingTo("8000");
    }

    @Test
    @DisplayName("Error RN-05: un segundo ingreso del mismo carro a las 15:00 no crea un cobro nuevo")
    void reingresoNoGeneraOtroCobro() {
        Cobro primero = servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 10, 0)).orElseThrow();
        Cobro segundo = servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 15, 0)).orElseThrow();

        assertThat(segundo.id()).isEqualTo(primero.id());
        assertThat(cobros.guardados).hasSize(1);
    }

    @Test
    @DisplayName("RN-04: el reingreso en otra franja conserva la tarifa del primer ingreso del día")
    void conservaLaFranjaDelPrimerIngreso() {
        servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 10, 0));
        Cobro reingresoNocturno =
                servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 22, 0)).orElseThrow();

        assertThat(reingresoNocturno.tarifaId()).isEqualTo(TarifasEnMemoria.CARRO_DIURNA);
    }

    @Test
    @DisplayName("S-02: un ingreso a las 03:00 pertenece al día operativo anterior")
    void madrugadaPerteneceAlDiaAnterior() {
        servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 23, 0));
        Cobro madrugada = servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(27, 3, 0)).orElseThrow();

        assertThat(madrugada.diaOperativo()).isEqualTo(LocalDate.of(2026, 11, 26));
        assertThat(cobros.guardados).hasSize(1);
    }

    @Test
    @DisplayName("A partir de las 06:00 empieza un día operativo nuevo y se genera otro cobro")
    void nuevoDiaOperativoGeneraOtroCobro() {
        servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 10, 0));
        servicio.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(27, 6, 0));

        assertThat(cobros.guardados).hasSize(2);
    }

    @Test
    @DisplayName("RN-01: una moto con tarifa $0 no genera cobro")
    void motoNoGeneraCobro() {
        Optional<Cobro> cobro = servicio.generarParaIngreso(SEDE, MOTO, TipoVehiculo.MOTO, el(26, 10, 0));

        assertThat(cobro).isEmpty();
        assertThat(cobros.guardados).isEmpty();
    }

    @Test
    @DisplayName("Sin tarifa configurada para esa hora, el ingreso se rechaza con un mensaje claro")
    void sinTarifaSeRechaza() {
        var sinTarifas = new GenerarCobroServicio(new TarifasEnMemoria(), cobros);

        assertThatThrownBy(() -> sinTarifas.generarParaIngreso(SEDE, CARRO, TipoVehiculo.CARRO, el(26, 10, 0)))
                .isInstanceOf(TarifaNoConfiguradaException.class)
                .hasMessageContaining("No hay una tarifa activa para CARRO");
    }
}
