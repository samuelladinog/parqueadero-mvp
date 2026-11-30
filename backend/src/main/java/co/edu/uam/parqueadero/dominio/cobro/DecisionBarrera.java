package co.edu.uam.parqueadero.dominio.cobro;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * Decisión del carril de salida (RN-06): la barrera abre si el vehículo no tiene cobros pendientes,
 * es decir, si el cobro del día está pagado o no existe. El motivo se muestra en la interfaz.
 *
 * @param abre si la barrera abre
 * @param motivo explicación que muestra la interfaz
 */
public record DecisionBarrera(boolean abre, String motivo) {

    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(Locale.of("es", "CO"));

    static {
        PESOS.setMaximumFractionDigits(0);
    }

    /**
     * Decide si la barrera abre: un cobro pendiente de cualquier día la mantiene cerrada, y un cobro del día
     * que no permite salir (pase vencido) también.
     *
     * @param pendiente un cobro sin pagar de la placa (de hoy o de un día anterior)
     * @param delDia    el cobro del día operativo actual, si existe
     * @return la decisión de la barrera
     */
    public static DecisionBarrera para(Optional<Cobro> pendiente, Optional<Cobro> delDia) {
        if (pendiente.isPresent()) {
            return new DecisionBarrera(false, "NO ABRE: tiene un cobro pendiente de " + pesos(pendiente.get().valor()));
        }
        return delDia
                .map(cobro -> !cobro.permiteSalida()
                        ? new DecisionBarrera(false, "NO ABRE: el pase del cobro está " + cobro.estado().nombre())
                        : new DecisionBarrera(true, "ABRE: " + (cobro.estado() == EstadoCobro.ANULADO
                                ? "el cobro del día fue anulado" : "pago registrado")))
                .orElseGet(() -> new DecisionBarrera(true, "ABRE: no tiene cobro hoy"));
    }

    private static String pesos(BigDecimal valor) {
        return PESOS.format(valor);
    }
}
