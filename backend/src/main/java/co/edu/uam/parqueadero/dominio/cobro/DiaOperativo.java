package co.edu.uam.parqueadero.dominio.cobro;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * El día operativo va de 06:00 a 05:59 del día siguiente (S-02).
 * Un ingreso a las 03:00 del martes pertenece al día operativo del lunes.
 */
public final class DiaOperativo {

    public static final LocalTime INICIO = LocalTime.of(6, 0);

    private DiaOperativo() {
    }

    public static LocalDate de(LocalDateTime momento) {
        LocalDate fecha = momento.toLocalDate();
        return momento.toLocalTime().isBefore(INICIO) ? fecha.minusDays(1) : fecha;
    }

    /** Último instante en que es válido un pase del día operativo (las 05:59:59 del día siguiente). */
    public static LocalDateTime fin(LocalDate diaOperativo) {
        return diaOperativo.plusDays(1).atTime(INICIO).minusSeconds(1);
    }
}
