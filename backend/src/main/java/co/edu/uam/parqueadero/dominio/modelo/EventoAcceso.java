package co.edu.uam.parqueadero.dominio.modelo;

import java.time.LocalDateTime;

/**
 * Registro de un ingreso o una salida de un vehículo en una sede.
 * El id es nulo hasta que el evento se guarda. La observación deja rastro de las acciones manuales
 * y el cupo indica dónde quedó parqueado el vehículo (en la salida, el cupo que se liberó).
 */
public record EventoAcceso(
        Long id,
        Long sedeId,
        Placa placa,
        TipoVehiculo tipoVehiculo,
        TipoEvento tipo,
        double confianza,
        boolean lecturaManual,
        String observacion,
        LocalDateTime fechaHora,
        Long cupoId) {

    public static EventoAcceso ingreso(Sede sede, Placa placa, TipoVehiculo tipoVehiculo,
                                       LecturaPlaca lectura, LocalDateTime fechaHora, Long cupoId) {
        return new EventoAcceso(null, sede.id(), placa, tipoVehiculo, TipoEvento.INGRESO,
                lectura.confianza(), lectura.manual(), lectura.observacion(), fechaHora, cupoId);
    }

    public static EventoAcceso salida(Sede sede, Placa placa, TipoVehiculo tipoVehiculo,
                                      LecturaPlaca lectura, LocalDateTime fechaHora, Long cupoLiberado) {
        return new EventoAcceso(null, sede.id(), placa, tipoVehiculo, TipoEvento.SALIDA,
                lectura.confianza(), lectura.manual(), lectura.observacion(), fechaHora, cupoLiberado);
    }

    public EventoAcceso conId(Long nuevoId) {
        return new EventoAcceso(nuevoId, sedeId, placa, tipoVehiculo, tipo, confianza, lecturaManual,
                observacion, fechaHora, cupoId);
    }
}
