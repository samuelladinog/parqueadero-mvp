package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.cobro.MedioPago;
import co.edu.uam.parqueadero.dominio.cobro.Pago;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fila de la tabla {@code pago} (migración V1): UNIQUE en cobro_id y en clave_idempotencia.
 */
@Entity
@Table(name = "pago")
public class PagoEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cobro_id", nullable = false, unique = true)
    private Long cobroId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 30)
    private MedioPago medio;

    @Column(name = "clave_idempotencia", nullable = false, unique = true, length = 100)
    private String claveIdempotencia;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    @Column(name = "pase_valido_hasta", nullable = false)
    private LocalDateTime paseValidoHasta;

    /** Constructor requerido por JPA. */
    protected PagoEntidad() {
        // requerido por JPA
    }

    /**
     * Fila a partir de un pago del dominio.
     *
     * @param pago pago del dominio
     * @return la fila
     */
    static PagoEntidad desde(Pago pago) {
        PagoEntidad entidad = new PagoEntidad();
        entidad.cobroId = pago.cobroId();
        entidad.valor = pago.valor();
        entidad.medio = pago.medio();
        entidad.claveIdempotencia = pago.claveIdempotencia();
        entidad.fechaPago = pago.fechaPago();
        entidad.paseValidoHasta = pago.paseValidoHasta();
        return entidad;
    }

    /**
     * {@return el pago del dominio}
     */
    Pago aDominio() {
        return new Pago(id, cobroId, valor, medio, claveIdempotencia, fechaPago, paseValidoHasta);
    }
}
