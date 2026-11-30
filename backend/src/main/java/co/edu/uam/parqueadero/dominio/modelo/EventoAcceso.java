package co.edu.uam.parqueadero.dominio.modelo;

import java.time.LocalDateTime;

/**
 * Registro de un ingreso o una salida de un vehículo en una sede.
 * El id es nulo hasta que el evento se guarda. La observación deja rastro de las acciones manuales
 * y el cupo indica dónde quedó parqueado el vehículo (en la salida, el cupo que se liberó).
 *
 * @param id identificador, o null si aún no se guarda
 * @param sedeId sede del carril
 * @param placa placa normalizada
 * @param tipoVehiculo carro o moto
 * @param tipo INGRESO o SALIDA
 * @param confianza confianza de la lectura (0 a 100)
 * @param lecturaManual si el operador digitó o validó la placa
 * @param observacion rastro de la acción manual, o null
 * @param fechaHora momento del evento
 * @param cupoId cupo ocupado en el ingreso o liberado en la salida, o null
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

    /**
     * Crea el evento de ingreso de un vehículo.
     *
     * @param sede sede del carril
     * @param placa placa normalizada
     * @param tipoVehiculo carro o moto
     * @param lectura lectura que dio origen al evento
     * @param fechaHora momento del ingreso
     * @param cupoId cupo asignado
     * @return el evento sin id
     */
    public static EventoAcceso ingreso(Sede sede, Placa placa, TipoVehiculo tipoVehiculo,
                                       LecturaPlaca lectura, LocalDateTime fechaHora, Long cupoId) {
        return new EventoAcceso(null, sede.id(), placa, tipoVehiculo, TipoEvento.INGRESO,
                lectura.confianza(), lectura.manual(), lectura.observacion(), fechaHora, cupoId);
    }

    /**
     * Crea el evento de salida de un vehículo.
     *
     * @param sede sede del carril
     * @param placa placa normalizada
     * @param tipoVehiculo carro o moto
     * @param lectura lectura que dio origen al evento
     * @param fechaHora momento de la salida
     * @param cupoLiberado cupo que se liberó, o null si no ocupaba ninguno
     * @return el evento sin id
     */
    public static EventoAcceso salida(Sede sede, Placa placa, TipoVehiculo tipoVehiculo,
                                      LecturaPlaca lectura, LocalDateTime fechaHora, Long cupoLiberado) {
        return new EventoAcceso(null, sede.id(), placa, tipoVehiculo, TipoEvento.SALIDA,
                lectura.confianza(), lectura.manual(), lectura.observacion(), fechaHora, cupoLiberado);
    }

    /**
     * Copia del evento con el id que asignó la persistencia.
     *
     * @param nuevoId identificador asignado
     * @return el evento con id
     */
    public EventoAcceso conId(Long nuevoId) {
        return new EventoAcceso(nuevoId, sedeId, placa, tipoVehiculo, tipo, confianza, lecturaManual,
                observacion, fechaHora, cupoId);
    }
}
