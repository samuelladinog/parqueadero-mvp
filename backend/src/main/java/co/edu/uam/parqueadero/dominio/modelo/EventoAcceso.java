package co.edu.uam.parqueadero.dominio.modelo;

import java.time.LocalDateTime;

/**
 * Registro de un ingreso o salida de un vehiculo.
 * El id es nulo hasta que se guarda el evento.
 */
public record EventoAcceso(
        Long id,
        Long sedeId,
        Placa placa,
        TipoVehiculo tipoVehiculo,
        TipoEvento tipo,
        double confianza,
        boolean lecturaManual,
        LocalDateTime fechaHora,
        Long cupoId) {

    public static EventoAcceso ingreso(Sede sede, Placa placa,
                                       TipoVehiculo tipoVehiculo,
                                       LecturaPlaca lectura,
                                       LocalDateTime fechaHora,
                                       Long cupoId) {
        return new EventoAcceso(null, sede.id(), placa,
                tipoVehiculo, TipoEvento.INGRESO,
                lectura.confianza(), lectura.manual(),
                fechaHora, cupoId);
    }

    public EventoAcceso conId(Long nuevoId) {
        return new EventoAcceso(nuevoId, sedeId, placa,
                tipoVehiculo, tipo, confianza,
                lecturaManual, fechaHora, cupoId);
    }
}
