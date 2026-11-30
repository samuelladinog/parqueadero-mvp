package co.edu.uam.parqueadero.dominio.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fila de la consulta de cobros del administrador (HU-10).
 *
 * @param id identificador del cobro
 * @param placa placa
 * @param sedeId sede
 * @param tarifaId tarifa aplicada
 * @param diaOperativo día operativo
 * @param valor valor cobrado
 * @param estado estado del cobro
 * @param fechaCreacion momento en que se generó
 */
public record CobroConsulta(
        Long id,
        String placa,
        Long sedeId,
        Long tarifaId,
        LocalDate diaOperativo,
        BigDecimal valor,
        String estado,
        LocalDateTime fechaCreacion) {
}
