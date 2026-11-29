package co.edu.uam.parqueadero.dominio.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
