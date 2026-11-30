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

    /** Cobro nuevo del primer ingreso del día operativo. */
    public static Cobro pendiente(Placa placa, Long sedeId, Long tarifaId, BigDecimal valor, LocalDateTime ingreso) {
        return new Cobro(null, placa, sedeId, tarifaId, DiaOperativo.de(ingreso), valor, ingreso,
                EstadoCobro.PENDIENTE);
    }

    public void pagar() {
        estado = estado.pagar();
    }

    public void vencer() {
        estado = estado.vencer();
    }

    public void anular() {
        estado = estado.anular();
    }

    public boolean permiteSalida() {
        return estado.permiteSalida();
    }

    public Cobro conId(Long nuevoId) {
        return new Cobro(nuevoId, placa, sedeId, tarifaId, diaOperativo, valor, fechaCreacion, estado);
    }

    public Long id() {
        return id;
    }

    public Placa placa() {
        return placa;
    }

    public Long sedeId() {
        return sedeId;
    }

    public Long tarifaId() {
        return tarifaId;
    }

    public LocalDate diaOperativo() {
        return diaOperativo;
    }

    public BigDecimal valor() {
        return valor;
    }

    public LocalDateTime fechaCreacion() {
        return fechaCreacion;
    }

    public EstadoCobro estado() {
        return estado;
    }
}
