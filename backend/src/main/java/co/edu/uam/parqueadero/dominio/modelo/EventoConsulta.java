package co.edu.uam.parqueadero.dominio.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
