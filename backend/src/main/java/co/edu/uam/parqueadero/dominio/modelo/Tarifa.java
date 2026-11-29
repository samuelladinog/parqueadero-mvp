package co.edu.uam.parqueadero.dominio.modelo;

import co.edu.uam.parqueadero.dominio.excepciones.TarifaInvalidaException;
import java.math.BigDecimal;
import java.time.LocalTime;

/** Tarifa por sede, tipo de vehiculo y franja horaria. */
public record Tarifa(Long id, Long sedeId, TipoVehiculo tipoVehiculo,
                     FranjaTarifaria franja, String nombre,
                     LocalTime horaInicio, LocalTime horaFin, BigDecimal valor,
                     boolean activa) {
    public Tarifa {
        if (sedeId == null || sedeId <= 0)
            throw new TarifaInvalidaException("La sede debe ser valida");
        if (tipoVehiculo == null)
            throw new TarifaInvalidaException("El tipo de vehiculo es obligatorio");
        if (franja == null)
            throw new TarifaInvalidaException("La franja es obligatoria");
        if (nombre == null || nombre.isBlank() || nombre.length() > 100)
            throw new TarifaInvalidaException("El nombre debe tener entre 1 y 100 caracteres");
        if (horaInicio == null || horaFin == null)
            throw new TarifaInvalidaException("Los horarios son obligatorios");
        if (horaInicio.equals(horaFin))
            throw new TarifaInvalidaException("La hora inicial debe ser diferente de la final");
        if (valor == null || valor.signum() < 0)
            throw new TarifaInvalidaException("La tarifa no puede ser negativa o nula");
    }

    /** Intervalo [inicio, fin). Para 18:00-06:00 cubre ambas partes de la noche. */
    public boolean aplicaEn(LocalTime hora) {
        if (hora == null)
            throw new TarifaInvalidaException("La hora de consulta es obligatoria");
        if (horaInicio.isBefore(horaFin)) {
            return !hora.isBefore(horaInicio) && hora.isBefore(horaFin);
        }
        return !hora.isBefore(horaInicio) || hora.isBefore(horaFin);
    }
}
