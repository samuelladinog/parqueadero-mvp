package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.excepciones.TarifaInvalidaException;
import co.edu.uam.parqueadero.dominio.modelo.FranjaTarifaria;
import co.edu.uam.parqueadero.dominio.modelo.Tarifa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioTarifas;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Configura tarifas sin depender de JPA. Se reutiliza TipoVehiculo de HU-02. */
@Service
public class AdministrarTarifasServicio {

    private final RepositorioTarifas repositorio;

    /**
     * Crea el servicio de tarifas.
     *
     * @param repositorio puerto de persistencia de las tarifas
     */
    public AdministrarTarifasServicio(RepositorioTarifas repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Lista las tarifas configuradas en una sede.
     *
     * @param sedeId identificador de la sede
     * @return tarifas de la sede, activas e inactivas
     */
    @Transactional(readOnly = true)
    public List<Tarifa> listar(Long sedeId) {
        validarSede(sedeId);
        return repositorio.listarPorSede(sedeId);
    }

    /**
     * Tarifa activa que aplica a una hora; la usa la generación del cobro (HU-07).
     *
     * @param sedeId sede
     * @param tipo tipo de vehículo
     * @param hora hora del ingreso
     * @return la tarifa que aplica, o vacío si no hay ninguna
     */
    @Transactional(readOnly = true)
    public Optional<Tarifa> buscarPorHora(Long sedeId, TipoVehiculo tipo, LocalTime hora) {
        validarSede(sedeId);
        if (tipo == null || hora == null)
            throw new TarifaInvalidaException("Tipo y hora son obligatorios");
        return repositorio.buscarPorHora(sedeId, tipo, hora);
    }

    /**
     * Crea o actualiza la tarifa activa de un tipo de vehículo y una franja (PUT idempotente).
     * Valida RN-02 (la nocturna es menor que la diurna, salvo la moto gratuita) y que las franjas
     * del mismo tipo no se crucen.
     *
     * @param sedeId identificador de la sede
     * @param tipo tipo de vehículo
     * @param franja franja diurna o nocturna
     * @param nombre nombre visible de la tarifa
     * @param horaInicio hora en que empieza la franja
     * @param horaFin hora en que termina la franja (puede pasar la medianoche)
     * @param valor valor en pesos
     * @return la tarifa guardada
     * @throws TarifaInvalidaException si los datos violan alguna regla
     */
    @Transactional
    public Tarifa configurar(Long sedeId, TipoVehiculo tipo, FranjaTarifaria franja,
                            String nombre, LocalTime horaInicio, LocalTime horaFin,
                            BigDecimal valor) {
        validarSede(sedeId);
        Tarifa actual = new Tarifa(null, sedeId, tipo, franja,
                nombre, horaInicio, horaFin, valor, true);

        // RN-02: precio nocturno estrictamente menor al diurno.
        // Excepcion acordable por el PO: moto gratuita en ambas franjas (RN-01).
        FranjaTarifaria otraFranja = franja == FranjaTarifaria.DIURNA
                ? FranjaTarifaria.NOCTURNA : FranjaTarifaria.DIURNA;
        var otra = repositorio.buscarActiva(sedeId, tipo, otraFranja);
        // Las franjas del mismo tipo no se pueden cruzar: el ingreso no sabría qué tarifa aplicar (RN-04).
        if (otra.isPresent() && seCruzan(actual, otra.get())) {
            throw new TarifaInvalidaException("El horario se cruza con la tarifa " + otraFranja.name().toLowerCase()
                    + " (" + otra.get().horaInicio() + " a " + otra.get().horaFin() + ")");
        }
        if (otra.isPresent()) {
            BigDecimal dia = franja == FranjaTarifaria.DIURNA ? valor : otra.get().valor();
            BigDecimal noche = franja == FranjaTarifaria.NOCTURNA ? valor : otra.get().valor();
            boolean motoGratis = tipo == TipoVehiculo.MOTO
                    && dia.signum() == 0 && noche.signum() == 0;
            if (!motoGratis && noche.compareTo(dia) >= 0) {
                throw new TarifaInvalidaException("La tarifa nocturna debe ser menor que la diurna");
            }
        }

        // PUT idempotente: si la combinacion existe, conserva su identificador.
        Long id = repositorio.buscarActiva(sedeId, tipo, franja)
                .map(Tarifa::id).orElse(null);
        return repositorio.guardar(new Tarifa(id, actual.sedeId(), tipo, franja,
                actual.nombre(), actual.horaInicio(), actual.horaFin(), actual.valor(), true));
    }

    /** Dos franjas se cruzan si alguna empieza dentro de la otra (funciona también si pasan la medianoche). */
    private static boolean seCruzan(Tarifa una, Tarifa otra) {
        return una.aplicaEn(otra.horaInicio()) || otra.aplicaEn(una.horaInicio());
    }

    private static void validarSede(Long sedeId) {
        if (sedeId == null || sedeId <= 0)
            throw new TarifaInvalidaException("La sede debe ser valida");
    }
}
