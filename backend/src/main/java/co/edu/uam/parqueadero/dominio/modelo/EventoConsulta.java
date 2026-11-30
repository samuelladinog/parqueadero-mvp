package co.edu.uam.parqueadero.dominio.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fila de la consulta de ingresos y salidas del administrador (HU-10).
 *
 * @param id identificador del evento
 * @param sedeId sede
 * @param cupoId cupo ocupado o liberado
 * @param usuarioId usuario que hizo la acción, si aplica
 * @param placa placa
 * @param tipoVehiculo carro o moto
 * @param tipo INGRESO o SALIDA
 * @param confianza confianza de la lectura (0 a 100)
 * @param lecturaManual si el operador digitó o validó la placa
 * @param accesoAutorizado si se permitió el paso
 * @param observacion rastro de la acción manual
 * @param fechaHora momento del evento
 */
public record EventoConsulta(
        Long id,
        Long sedeId,
        Long cupoId,
        Long usuarioId,
        String placa,
        String tipoVehiculo,
        String tipo,
        BigDecimal confianza,
        boolean lecturaManual,
        boolean accesoAutorizado,
        String observacion,
        LocalDateTime fechaHora) {
}
