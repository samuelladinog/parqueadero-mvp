package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.clasificacion.ClasificadorVehiculo;
import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.excepciones.LecturaDudosaException;
import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.EstadoCupo;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.Sede;
import co.edu.uam.parqueadero.dominio.modelo.TipoEvento;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioSedes;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de HU-09: decisión de la barrera (RN-06) y liberación del cupo. */
class RegistrarSalidaServicioTest {

    private static final Sede SEDE = new Sede(1L, "Sede centro", 85.0);
    // 26 de noviembre de 2026, 14:00 en Bogotá
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-26T19:00:00Z"), ZoneId.of("America/Bogota"));
    private static final LocalDateTime HOY_10AM = LocalDateTime.of(2026, 11, 26, 10, 0);

    private final CobrosEnMemoria cobros = new CobrosEnMemoria();
    private final PagosEnMemoria pagos = new PagosEnMemoria();
    private final List<EventoAcceso> eventos = new ArrayList<>();
    private final RepositorioEventos repoEventos = evento -> {
        EventoAcceso conId = evento.conId((long) eventos.size() + 1);
        eventos.add(conId);
        return conId;
    };
    private final ConsultaEventos historial = (placa, sedeId) -> eventos.stream()
            .filter(e -> e.placa().equals(placa) && e.sedeId().equals(sedeId))
            .reduce((primero, ultimo) -> ultimo);
    private final ControlCupos controlCupos = mock(ControlCupos.class);
    private final RepositorioSedes sedes = id -> id.equals(SEDE.id()) ? Optional.of(SEDE) : Optional.empty();

    private final RegistrarSalidaServicio salida = new RegistrarSalidaServicio(
            ClasificadorVehiculo.conReglasColombianas(), sedes, cobros, repoEventos, historial, controlCupos, RELOJ,
            (sedeId, placa) -> { });
    private final RegistrarPagoServicio caja = new RegistrarPagoServicio(cobros, pagos, RELOJ);

    private Cobro cobroPendiente(String placa, LocalDateTime ingreso) {
        return cobros.guardar(Cobro.pendiente(Placa.de(placa), SEDE.id(), 1L, new BigDecimal("10000"), ingreso));
    }

    /** Simula que el vehículo entró antes y quedó en el cupo indicado. */
    private void entroEnElCupo(String placa, Long cupoId) {
        repoEventos.guardar(new EventoAcceso(null, SEDE.id(), Placa.de(placa), TipoVehiculo.CARRO, TipoEvento.INGRESO,
                95.0, false, null, HOY_10AM, cupoId));
    }

    private static AdaptadorCamaraLpr camara(String placa) {
        return new AdaptadorCamaraLpr(new ResultadoCamaraLpr(placa, 0.95));
    }

    @Test
    @DisplayName("Éxito: carro con cobro pagado → ABRE y registra el evento SALIDA")
    void abreConCobroPagado() {
        Cobro cobro = cobroPendiente("ABC123", HOY_10AM);
        caja.pagarEnEfectivo(SEDE.id(), cobro.id(), null);

        var resultado = salida.registrar(SEDE.id(), camara("ABC123"));

        assertThat(resultado.decision().abre()).isTrue();
        assertThat(resultado.decision().motivo()).isEqualTo("ABRE: pago registrado");
        assertThat(resultado.salida()).hasValueSatisfying(e -> {
            assertThat(e.tipo()).isEqualTo(TipoEvento.SALIDA);
            assertThat(e.placa()).isEqualTo(Placa.de("ABC123"));
        });
    }

    @Test
    @DisplayName("Error: carro con cobro pendiente → NO ABRE, muestra el motivo y no registra salida")
    void noAbreConCobroPendiente() {
        cobroPendiente("ABC123", HOY_10AM);

        var resultado = salida.registrar(SEDE.id(), camara("ABC123"));

        assertThat(resultado.decision().abre()).isFalse();
        assertThat(resultado.decision().motivo()).startsWith("NO ABRE: tiene un cobro pendiente de")
                .contains("10.000");
        assertThat(resultado.salida()).isEmpty();
        assertThat(eventos).isEmpty();
    }

    @Test
    @DisplayName("RN-06: sin cobro del día (moto a $0) la barrera abre")
    void abreSinCobro() {
        var resultado = salida.registrar(SEDE.id(), camara("XYZ98B"));

        assertThat(resultado.decision().abre()).isTrue();
        assertThat(resultado.decision().motivo()).isEqualTo("ABRE: no tiene cobro hoy");
        assertThat(resultado.salida()).hasValueSatisfying(e -> assertThat(e.tipoVehiculo()).isEqualTo(TipoVehiculo.MOTO));
    }

    @Test
    @DisplayName("Un carro que entró anoche y no ha pagado no sale aunque hoy no tenga cobro")
    void noAbreConCobroPendienteDeAyer() {
        cobroPendiente("ABC123", LocalDateTime.of(2026, 11, 25, 20, 0));

        var resultado = salida.registrar(SEDE.id(), camara("ABC123"));

        assertThat(resultado.decision().abre()).isFalse();
    }

    @Test
    @DisplayName("Un pase vencido no abre la barrera aunque el cobro se haya pagado")
    void noAbreConPaseVencido() {
        Cobro cobro = cobroPendiente("ABC123", HOY_10AM);
        caja.pagarEnEfectivo(SEDE.id(), cobro.id(), null);
        Cobro pagado = cobros.buscarPorId(cobro.id()).orElseThrow();
        pagado.vencer();
        cobros.guardar(pagado);

        var resultado = salida.registrar(SEDE.id(), camara("ABC123"));

        assertThat(resultado.decision().abre()).isFalse();
        assertThat(resultado.decision().motivo()).isEqualTo("NO ABRE: el pase del cobro está VENCIDO");
        assertThat(resultado.salida()).isEmpty();
    }

    @Test
    @DisplayName("Un cobro anulado no bloquea la salida")
    void abreConCobroAnulado() {
        Cobro cobro = cobroPendiente("ABC123", HOY_10AM);
        cobro.anular();
        cobros.guardar(cobro);

        var resultado = salida.registrar(SEDE.id(), camara("ABC123"));

        assertThat(resultado.decision().abre()).isTrue();
        assertThat(resultado.decision().motivo()).isEqualTo("ABRE: el cobro del día fue anulado");
    }

    @Test
    @DisplayName("Con pase vigente el carro sale y al volver a entrar no se genera un cobro nuevo")
    void conPaseVigenteSaleYReingresaSinCobroNuevo() {
        var generarCobro = new GenerarCobroServicio(TarifasEnMemoria.deDemo(SEDE.id()), cobros);
        Cobro cobro = generarCobro.generarParaIngreso(SEDE.id(), Placa.de("ABC123"), TipoVehiculo.CARRO, HOY_10AM)
                .orElseThrow();
        caja.pagarEnEfectivo(SEDE.id(), cobro.id(), null);

        assertThat(salida.registrar(SEDE.id(), camara("ABC123")).decision().abre()).isTrue();
        var reingreso = generarCobro.generarParaIngreso(SEDE.id(), Placa.de("ABC123"), TipoVehiculo.CARRO,
                LocalDateTime.of(2026, 11, 26, 15, 0));

        assertThat(reingreso).hasValueSatisfying(c -> assertThat(c.id()).isEqualTo(cobro.id()));
        assertThat(cobros.guardados).hasSize(1);
        assertThat(salida.registrar(SEDE.id(), camara("ABC123")).decision().abre()).isTrue();
    }

    @Test
    @DisplayName("Una lectura dudosa en la salida pide validación del operador")
    void lecturaDudosaPideValidacion() {
        assertThatThrownBy(() -> salida.registrar(SEDE.id(), new AdaptadorCamaraLpr(new ResultadoCamaraLpr("ABC123", 0.40))))
                .isInstanceOf(LecturaDudosaException.class);
    }

    @Test
    @DisplayName("HU-04: al salir con la barrera abierta se libera el cupo que ocupaba el vehículo")
    void alSalirLiberaElCupo() {
        entroEnElCupo("ABC123", 7L);
        Cobro cobro = cobroPendiente("ABC123", HOY_10AM);
        caja.pagarEnEfectivo(SEDE.id(), cobro.id(), null);
        when(controlCupos.liberarCupo(7L)).thenReturn(new Cupo(7L, SEDE.id(), "C01", TipoVehiculo.CARRO,
                EstadoCupo.DISPONIBLE));

        var resultado = salida.registrar(SEDE.id(), camara("ABC123"));

        verify(controlCupos).liberarCupo(7L);
        assertThat(resultado.salida()).hasValueSatisfying(e -> assertThat(e.cupoId()).isEqualTo(7L));
    }

    @Test
    @DisplayName("HU-04: si la barrera no abre, el cupo sigue ocupado")
    void sinPagoNoLiberaElCupo() {
        entroEnElCupo("ABC123", 7L);
        cobroPendiente("ABC123", HOY_10AM);

        salida.registrar(SEDE.id(), camara("ABC123"));

        verifyNoInteractions(controlCupos);
    }

    @Test
    @DisplayName("HU-04: una segunda salida seguida no intenta liberar otra vez el cupo")
    void segundaSalidaNoLiberaDosVeces() {
        entroEnElCupo("XYZ98B", 3L);
        when(controlCupos.liberarCupo(3L)).thenReturn(new Cupo(3L, SEDE.id(), "M01", TipoVehiculo.MOTO,
                EstadoCupo.DISPONIBLE));

        salida.registrar(SEDE.id(), camara("XYZ98B"));
        var segunda = salida.registrar(SEDE.id(), camara("XYZ98B"));

        verify(controlCupos).liberarCupo(3L);
        assertThat(segunda.salida()).hasValueSatisfying(e -> assertThat(e.cupoId()).isNull());
    }
}
