package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.clasificacion.ClasificadorVehiculo;
import co.edu.uam.parqueadero.dominio.excepciones.LecturaDudosaException;
import co.edu.uam.parqueadero.dominio.excepciones.PlacaInvalidaException;
import co.edu.uam.parqueadero.dominio.excepciones.SedeNoEncontradaException;
import co.edu.uam.parqueadero.dominio.excepciones.VehiculoNoClasificableException;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.Sede;
import co.edu.uam.parqueadero.dominio.modelo.TipoEvento;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.excepciones.VehiculoYaIngresadoException;
import co.edu.uam.parqueadero.dominio.puertos.BloqueoDePlaca;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioSedes;
import co.edu.uam.parqueadero.infraestructura.lector.AdaptadorCamaraLpr;
import co.edu.uam.parqueadero.infraestructura.lector.LectorManual;
import co.edu.uam.parqueadero.infraestructura.lector.LectorValidadoPorOperador;
import co.edu.uam.parqueadero.infraestructura.lector.ResultadoCamaraLpr;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.EstadoCupo;
import co.edu.uam.parqueadero.dominio.excepciones.ParqueaderoLlenoException;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Pruebas unitarias del ingreso (HU-01, HU-02, HU-03, HU-04 y HU-07) con repositorios en memoria. */
class RegistrarIngresoServicioTest {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-26T15:00:00Z"), BOGOTA);
    private static final Sede SEDE = new Sede(1L, "Sede centro", 85.0);

    private final EventosEnMemoria eventos = new EventosEnMemoria();
    private final CobrosEnMemoria cobros = new CobrosEnMemoria();
    private final RepositorioSedes sedes = id -> id.equals(SEDE.id()) ? Optional.of(SEDE) : Optional.empty();
    private final GenerarCobroServicio generarCobro =
            new GenerarCobroServicio(TarifasEnMemoria.deDemo(SEDE.id()), cobros);
    /** En las pruebas unitarias no hay concurrencia: el bloqueo no hace nada. */
    private static final BloqueoDePlaca SIN_BLOQUEO = (sedeId, placa) -> { };
    private final ControlCupos controlCupos = mock(ControlCupos.class);
    private final ConsultaEventos historial = (placa, sedeId) -> eventos.guardados.stream()
            .filter(e -> e.placa().equals(placa) && e.sedeId().equals(sedeId))
            .reduce((primero, ultimo) -> ultimo);
    private final RegistrarIngresoServicio servicio = new RegistrarIngresoServicio(
            ClasificadorVehiculo.conReglasColombianas(), sedes, eventos, generarCobro, RELOJ, controlCupos, historial, SIN_BLOQUEO);

    @BeforeEach
    void hayCuposDisponibles() {
        when(controlCupos.asignarCupo(anyLong(), any()))
                .thenAnswer(i -> new Cupo(10L, i.getArgument(0), "C01", i.getArgument(1), EstadoCupo.OCUPADO));
    }

    @Test
    @DisplayName("HU-07: el primer ingreso del día genera un cobro PENDIENTE; la lectura dudosa no genera nada")
    void elIngresoGeneraElCobroDelDia() {
        servicio.registrar(1L, camara("ABC123", 0.95));
        assertThatThrownBy(() -> servicio.registrar(1L, camara("XYZ789", 0.40)))
                .isInstanceOf(LecturaDudosaException.class);

        assertThat(cobros.guardados).singleElement().satisfies(cobro -> {
            assertThat(cobro.placa()).isEqualTo(Placa.de("ABC123"));
            assertThat(cobro.estado().nombre()).isEqualTo("PENDIENTE");
        });
    }

    @Test
    @DisplayName("Éxito: 'abc 123' con confianza 0.95 registra un INGRESO de ABC123 con fecha, hora y sede")
    void registraIngresoConConfianzaSuficiente() {
        when(controlCupos.asignarCupo(1L, TipoVehiculo.CARRO))
                .thenReturn(new Cupo(10L, 1L, "C01", TipoVehiculo.CARRO, EstadoCupo.OCUPADO));
        EventoAcceso evento = servicio.registrar(1L, camara("abc 123", 0.95));

        assertThat(evento.id()).isNotNull();
        assertThat(evento.cupoId()).isEqualTo(10L);
        assertThat(evento.placa()).isEqualTo(Placa.de("ABC123"));
        assertThat(evento.tipo()).isEqualTo(TipoEvento.INGRESO);
        assertThat(evento.tipoVehiculo()).isEqualTo(TipoVehiculo.CARRO);
        assertThat(evento.sedeId()).isEqualTo(1L);
        assertThat(evento.confianza()).isEqualTo(95.0);
        assertThat(evento.lecturaManual()).isFalse();
        assertThat(evento.fechaHora()).isEqualTo(LocalDateTime.of(2026, 11, 26, 10, 0));
        assertThat(eventos.guardados).containsExactly(evento);
    }

    @Test
    @DisplayName("Una confianza exactamente igual al umbral también se acepta")
    void aceptaConfianzaIgualAlUmbral() {
        when(controlCupos.asignarCupo(1L, TipoVehiculo.MOTO))
                .thenReturn(new Cupo(20L, 1L, "M01", TipoVehiculo.MOTO, EstadoCupo.OCUPADO));
        EventoAcceso evento = servicio.registrar(1L, camara("XYZ98B", 0.85));

        assertThat(evento.tipoVehiculo()).isEqualTo(TipoVehiculo.MOTO);
    }

    @Test
    @DisplayName("Error: 'AB-12' se rechaza con 'formato de placa inválido' y no se registra nada")
    void rechazaFormatoInvalido() {
        assertThatThrownBy(() -> servicio.registrar(1L, camara("AB-12", 0.99)))
                .isInstanceOf(VehiculoNoClasificableException.class)
                .hasMessageStartingWith("Formato de placa inválido");
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    @DisplayName("Una placa vacía se rechaza y no se registra nada")
    void rechazaPlacaVacia() {
        assertThatThrownBy(() -> servicio.registrar(1L, camara("  ", 0.99)))
                .isInstanceOf(PlacaInvalidaException.class);
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    @DisplayName("Confianza menor al umbral: no registra y pide validación del operador")
    void noRegistraLecturaDudosa() {
        assertThatThrownBy(() -> servicio.registrar(1L, camara("ABC123", 0.40)))
                .isInstanceOf(LecturaDudosaException.class)
                .hasMessageContaining("menor al umbral");
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    @DisplayName("El lector manual es intercambiable con la cámara y marca la lectura como manual")
    void aceptaLectorManual() {
        when(controlCupos.asignarCupo(1L, TipoVehiculo.CARRO))
                .thenReturn(new Cupo(10L, 1L, "C01", TipoVehiculo.CARRO, EstadoCupo.OCUPADO));
        EventoAcceso evento = servicio.registrar(1L, new LectorManual("abc-123"));

        assertThat(evento.placa()).isEqualTo(Placa.de("ABC123"));
        assertThat(evento.lecturaManual()).isTrue();
        assertThat(evento.confianza()).isEqualTo(100.0);
    }

    @Test
    @DisplayName("Una sede que no existe se rechaza")
    void rechazaSedeInexistente() {
        assertThatThrownBy(() -> servicio.registrar(99L, camara("ABC123", 0.95)))
                .isInstanceOf(SedeNoEncontradaException.class);
    }

    @Test
    void rechazaIngresoCuandoNoHayCupos() {
        when(controlCupos.asignarCupo(1L, TipoVehiculo.CARRO))
                .thenThrow(new ParqueaderoLlenoException(TipoVehiculo.CARRO));

        assertThatThrownBy(() -> servicio.registrar(1L, camara("ABC123", 0.95)))
                .isInstanceOf(ParqueaderoLlenoException.class)
                .hasMessageContaining("LLENO");

        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    void lecturaDudosaNoOcupaCupo() {
        assertThatThrownBy(() -> servicio.registrar(1L, camara("ABC123", 0.40)))
                .isInstanceOf(LecturaDudosaException.class);

        verifyNoInteractions(controlCupos);
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    @DisplayName("HU-03 éxito: confianza 40 con umbral 85, el operador corrige la placa y queda como lectura manual")
    void registraLecturaDudosaCorregidaPorElOperador() {
        assertThatThrownBy(() -> servicio.registrar(1L, camara("ABC128", 0.40)))
                .isInstanceOf(LecturaDudosaException.class);

        EventoAcceso evento = servicio.registrar(1L, new LectorValidadoPorOperador("ABC128", "abc 123", 40.0));

        assertThat(evento.placa()).isEqualTo(Placa.de("ABC123"));
        assertThat(evento.lecturaManual()).isTrue();
        assertThat(evento.confianza()).isEqualTo(40.0);
        assertThat(evento.observacion()).isEqualTo("Lectura corregida por el operador: la cámara leyó ABC128");
        assertThat(eventos.guardados).containsExactly(evento);
    }

    @Test
    @DisplayName("HU-03: el operador confirma la placa leída sin cambiarla")
    void registraLecturaDudosaConfirmadaPorElOperador() {
        EventoAcceso evento = servicio.registrar(1L, new LectorValidadoPorOperador("ABC-123", "ABC123", 40.0));

        assertThat(evento.lecturaManual()).isTrue();
        assertThat(evento.observacion()).isEqualTo("Lectura confirmada por el operador");
    }

    @Test
    @DisplayName("HU-03 error: el operador envía una placa vacía y se rechaza sin registrar")
    void rechazaValidacionConPlacaVacia() {
        assertThatThrownBy(() -> servicio.registrar(1L, new LectorValidadoPorOperador("ABC128", "  ", 40.0)))
                .isInstanceOf(PlacaInvalidaException.class)
                .hasMessage("La placa no puede estar vacía");
        assertThat(eventos.guardados).isEmpty();
    }

    @Test
    @DisplayName("HU-03: el umbral depende de la sede, no del código")
    void elUmbralSeConfiguraPorSede() {
        Sede sedeExigente = new Sede(2L, "Sede norte", 99.0);
        RepositorioSedes dosSedes = id -> id.equals(2L) ? Optional.of(sedeExigente) : sedes.buscarPorId(id);
        RegistrarIngresoServicio conDosSedes =
                new RegistrarIngresoServicio(ClasificadorVehiculo.conReglasColombianas(), dosSedes, eventos, generarCobro, RELOJ, controlCupos, historial, SIN_BLOQUEO);

        assertThat(conDosSedes.registrar(1L, camara("ABC123", 0.95)).lecturaManual()).isFalse();
        assertThatThrownBy(() -> conDosSedes.registrar(2L, camara("ABC123", 0.95)))
                .isInstanceOf(LecturaDudosaException.class);
    }

    @Test
    @DisplayName("Un vehículo que ya está dentro no vuelve a ingresar ni ocupa otro cupo")
    void rechazaUnSegundoIngresoSinSalida() {
        servicio.registrar(1L, camara("ABC123", 0.95));

        assertThatThrownBy(() -> servicio.registrar(1L, camara("ABC123", 0.95)))
                .isInstanceOf(VehiculoYaIngresadoException.class)
                .hasMessage("El vehículo ABC123 ya está dentro del parqueadero; registre primero su salida");
        verify(controlCupos, times(1)).asignarCupo(1L, TipoVehiculo.CARRO);
        assertThat(eventos.guardados).hasSize(1);
    }

    private static AdaptadorCamaraLpr camara(String placa, double score) {
        return new AdaptadorCamaraLpr(new ResultadoCamaraLpr(placa, score));
    }

    /** Repositorio de eventos en memoria que asigna ids consecutivos. */
    private static final class EventosEnMemoria implements RepositorioEventos {
        private final List<EventoAcceso> guardados = new ArrayList<>();

        @Override
        public EventoAcceso guardar(EventoAcceso evento) {
            EventoAcceso conId = evento.conId((long) guardados.size() + 1);
            guardados.add(conId);
            return conId;
        }
    }
}
