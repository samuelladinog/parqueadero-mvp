package co.edu.uam.parqueadero.dominio.clasificacion;

import co.edu.uam.parqueadero.dominio.excepciones.VehiculoNoClasificableException;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;

import java.util.List;

/**
 * Determina si un vehículo es carro o moto a partir de su placa (F-02).
 * Recorre las reglas recibidas y usa la primera que reconozca la placa; si ninguna aplica, la rechaza.
 */
public class ClasificadorVehiculo {

    private final List<ReglaClasificacion> reglas;

    /**
     * Crea el clasificador con un conjunto de reglas.
     *
     * @param reglas estrategias que reconocen cada tipo de placa
     */
    public ClasificadorVehiculo(List<ReglaClasificacion> reglas) {
        if (reglas == null || reglas.isEmpty()) {
            throw new IllegalArgumentException("El clasificador necesita al menos una regla");
        }
        this.reglas = List.copyOf(reglas);
    }

    /** {@return clasificador con las reglas colombianas de carro y moto} */
    public static ClasificadorVehiculo conReglasColombianas() {
        return new ClasificadorVehiculo(List.of(ReglaPorFormato.CARRO, ReglaPorFormato.MOTO));
    }

    /**
     * Determina el tipo de vehículo aplicando la primera regla que reconozca la placa.
     *
     * @param placa placa normalizada
     * @return carro o moto
     * @throws VehiculoNoClasificableException si ninguna regla reconoce el formato
     */
    public TipoVehiculo clasificar(Placa placa) {
        return reglas.stream()
                .filter(regla -> regla.aplicaA(placa))
                .map(ReglaClasificacion::tipo)
                .findFirst()
                .orElseThrow(() -> new VehiculoNoClasificableException(placa));
    }
}
