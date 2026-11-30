package co.edu.uam.parqueadero.dominio.cobro;

import co.edu.uam.parqueadero.dominio.modelo.Placa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Cobro de una placa en una sede durante un día operativo (F-03). Hay uno solo por (placa, sede, día) (RN-05)
 * y guarda la tarifa y el valor con los que se calculó (RN-07). Su comportamiento depende de su {@link EstadoCobro}.
 */
public class Cobro {

    private final Long id;
    private final Placa placa;
    private final Long sedeId;
    private final Long tarifaId;
    private final LocalDate diaOperativo;
    private final BigDecimal valor;
    private final LocalDateTime fechaCreacion;
    private EstadoCobro estado;

    /**
     * Reconstruye un cobro existente (por ejemplo, desde la base de datos).
     *
     * @param id identificador, o null si aún no se guarda
     * @param placa placa del vehículo
     * @param sedeId sede donde se generó
     * @param tarifaId tarifa aplicada (RN-07)
     * @param diaOperativo día operativo del cobro
     * @param valor valor cobrado (RN-07)
     * @param fechaCreacion momento en que se generó
     * @param estado estado actual del ciclo de vida
     */
    public Cobro(Long id, Placa placa, Long sedeId, Long tarifaId, LocalDate diaOperativo,
                 BigDecimal valor, LocalDateTime fechaCreacion, EstadoCobro estado) {
        this.id = id;
        this.placa = Objects.requireNonNull(placa);
        this.sedeId = Objects.requireNonNull(sedeId);
        this.tarifaId = Objects.requireNonNull(tarifaId);
        this.diaOperativo = Objects.requireNonNull(diaOperativo);
        this.valor = Objects.requireNonNull(valor);
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion);
        this.estado = Objects.requireNonNull(estado);
    }

    /**
     * Cobro nuevo del primer ingreso del día operativo, en estado pendiente.
     *
     * @param placa placa del vehículo
     * @param sedeId sede del ingreso
     * @param tarifaId tarifa aplicada (RN-07)
     * @param valor valor de la tarifa (RN-07)
     * @param ingreso momento del ingreso; define el día operativo
     * @return el cobro sin id
     */
    public static Cobro pendiente(Placa placa, Long sedeId, Long tarifaId, BigDecimal valor, LocalDateTime ingreso) {
        return new Cobro(null, placa, sedeId, tarifaId, DiaOperativo.de(ingreso), valor, ingreso,
                EstadoCobro.PENDIENTE);
    }

    /**
     * Marca el cobro como pagado.
     *
     * @throws co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException si el estado actual no lo permite
     */
    public void pagar() {
        estado = estado.pagar();
    }

    /**
     * Marca como vencido el pase de un cobro pagado.
     *
     * @throws co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException si el estado actual no lo permite
     */
    public void vencer() {
        estado = estado.vencer();
    }

    /**
     * Anula un cobro pendiente.
     *
     * @throws co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException si el estado actual no lo permite
     */
    public void anular() {
        estado = estado.anular();
    }

    /**
     * Indica si el estado del cobro permite abrir la barrera (RN-06).
     *
     * @return {@code true} si está pagado o anulado
     */
    public boolean permiteSalida() {
        return estado.permiteSalida();
    }

    /**
     * Copia del cobro con el id que asignó la persistencia.
     *
     * @param nuevoId identificador asignado
     * @return el cobro con id
     */
    public Cobro conId(Long nuevoId) {
        return new Cobro(nuevoId, placa, sedeId, tarifaId, diaOperativo, valor, fechaCreacion, estado);
    }

    /** {@return identificador del cobro, o null si aún no se guarda} */
    public Long id() {
        return id;
    }

    /** {@return placa del vehículo} */
    public Placa placa() {
        return placa;
    }

    /** {@return sede donde se generó el cobro} */
    public Long sedeId() {
        return sedeId;
    }

    /** {@return tarifa aplicada (RN-07)} */
    public Long tarifaId() {
        return tarifaId;
    }

    /** {@return día operativo del cobro (06:00 a 05:59)} */
    public LocalDate diaOperativo() {
        return diaOperativo;
    }

    /** {@return valor cobrado en pesos} */
    public BigDecimal valor() {
        return valor;
    }

    /** {@return momento en que se generó el cobro} */
    public LocalDateTime fechaCreacion() {
        return fechaCreacion;
    }

    /** {@return estado actual del cobro} */
    public EstadoCobro estado() {
        return estado;
    }
}
