package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.Placa;

import java.util.Optional;

/**
 * Puerto de solo lectura sobre los eventos de acceso (ISP): el carril de salida lo usa para saber
 * qué cupo ocupa el vehículo, sin poder modificar el historial.
 */
public interface ConsultaEventos {

    /**
     * Último evento (ingreso o salida) de la placa en la sede, o vacío si nunca ha pasado por ella.
     *
     * @param placa placa del vehículo
     * @param sedeId identificador de la sede
     * @return el último evento, o vacío
     */
    Optional<EventoAcceso> ultimoEvento(Placa placa, Long sedeId);
}
