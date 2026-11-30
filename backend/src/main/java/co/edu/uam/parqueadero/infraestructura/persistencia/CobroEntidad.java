package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.cobro.EstadoCobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fila de la tabla {@code cobro} (migración V1), con UNIQUE (placa, sede_id, dia_operativo) para RN-05.
 */
@Entity
@Table(name = "cobro")
public class CobroEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 15)
    private String placa;

    @Column(name = "sede_id", nullable = false)
    private Long sedeId;

    @Column(name = "tarifa_id", nullable = false)
    private Long tarifaId;

    @Column(name = "dia_operativo", nullable = false)
    private LocalDate diaOperativo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    /** Constructor requerido por JPA. */
    protected CobroEntidad() {
        // requerido por JPA
    }

    /**
     * Fila nueva a partir de un cobro del dominio.
     *
     * @param cobro cobro del dominio
     * @return la fila
     */
    static CobroEntidad nueva(Cobro cobro) {
        CobroEntidad entidad = new CobroEntidad();
        entidad.placa = cobro.placa().valor();
        entidad.sedeId = cobro.sedeId();
        entidad.tarifaId = cobro.tarifaId();
        entidad.diaOperativo = cobro.diaOperativo();
        entidad.valor = cobro.valor();
        entidad.fechaCreacion = cobro.fechaCreacion();
        entidad.estado = cobro.estado().nombre();
        return entidad;
    }

    /**
     * Solo el estado cambia después de creado: los datos del cálculo quedan fijos (RN-07).
     *
     * @param cobro cobro con el estado nuevo
     */
    void actualizarEstado(Cobro cobro) {
        estado = cobro.estado().nombre();
    }

    /**
     * {@return el cobro del dominio}
     */
    Cobro aDominio() {
        return new Cobro(id, Placa.de(placa), sedeId, tarifaId, diaOperativo, valor, fechaCreacion,
                EstadoCobro.desdeNombre(estado));
    }
}
