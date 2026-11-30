package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.modelo.FranjaTarifaria;
import co.edu.uam.parqueadero.dominio.modelo.Tarifa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/** Puerto de persistencia de las tarifas (HU-05). */
public interface RepositorioTarifas {
    /**
     * {@return la tarifa activa de esa combinación, o vacío}
     *
     * @param sedeId sede
     * @param tipo tipo de vehículo
     * @param franja franja
     */
    Optional<Tarifa> buscarActiva(Long sedeId, TipoVehiculo tipo, FranjaTarifaria franja);
    /**
     * Retorna la tarifa activa para una hora local; sin coincidencia devuelve Optional.empty().
     *
     * @param sedeId identificador de la sede
     * @param tipo tipo de vehículo
     * @param hora hora local
     * @return la tarifa que aplica, o vacío
     */
    Optional<Tarifa> buscarPorHora(Long sedeId, TipoVehiculo tipo, LocalTime hora);
    /**
     * {@return tarifas de la sede}
     *
     * @param sedeId sede
     */
    List<Tarifa> listarPorSede(Long sedeId);
    /**
     * {@return la tarifa guardada, con su id}
     *
     * @param tarifa tarifa a guardar
     */
    Tarifa guardar(Tarifa tarifa);
}
