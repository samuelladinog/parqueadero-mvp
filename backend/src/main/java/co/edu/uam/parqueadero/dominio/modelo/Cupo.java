package co.edu.uam.parqueadero.dominio.modelo;

import co.edu.uam.parqueadero.dominio.excepciones.CupoNoDisponibleException;
import co.edu.uam.parqueadero.dominio.excepciones.CupoNoOcupadoException;

import java.util.Objects;

/**
 * Espacio de parqueo de una sede para un tipo de vehículo. Solo un cupo disponible se puede ocupar
 * y solo uno ocupado se puede liberar (HU-04).
 */
public class Cupo {

    private final Long id;
    private final Long sedeId;
    private final String codigo;
    private final TipoVehiculo tipoVehiculo;
    private EstadoCupo estado;

    /**
     * Crea un cupo.
     *
     * @param id identificador, o null si aún no se guarda
     * @param sedeId sede a la que pertenece
     * @param codigo código visible, por ejemplo C-01
     * @param tipoVehiculo tipo de vehículo que admite
     * @param estado estado actual
     */
    public Cupo(Long id, Long sedeId, String codigo,
                TipoVehiculo tipoVehiculo, EstadoCupo estado) {

        this.id = id;
        this.sedeId = Objects.requireNonNull(sedeId);
        this.codigo = Objects.requireNonNull(codigo);
        this.tipoVehiculo = Objects.requireNonNull(tipoVehiculo);
        this.estado = Objects.requireNonNull(estado);
    }

    /** {@return {@code true} si el cupo está libre} */
    public boolean estaDisponible() {
        return estado == EstadoCupo.DISPONIBLE;
    }

    /**
     * Ocupa el cupo.
     *
     * @throws CupoNoDisponibleException si el cupo no está disponible
     */
    public void ocupar() {
        if (!estaDisponible()) {
            throw new CupoNoDisponibleException();
        }

        estado = EstadoCupo.OCUPADO;
    }

    /**
     * Libera el cupo.
     *
     * @throws CupoNoOcupadoException si el cupo no estaba ocupado
     */
    public void liberar() {
        if (estado != EstadoCupo.OCUPADO) {
            throw new CupoNoOcupadoException();
        }

        estado = EstadoCupo.DISPONIBLE;
    }

    /** {@return identificador del cupo} */
    public Long getId() {
        return id;
    }

    /** {@return sede a la que pertenece} */
    public Long getSedeId() {
        return sedeId;
    }

    /** {@return código visible del cupo} */
    public String getCodigo() {
        return codigo;
    }

    /** {@return tipo de vehículo que admite} */
    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    /** {@return estado actual del cupo} */
    public EstadoCupo getEstado() {
        return estado;
    }
}
