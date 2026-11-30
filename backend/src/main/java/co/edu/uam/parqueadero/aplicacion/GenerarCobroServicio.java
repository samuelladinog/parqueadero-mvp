package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.cobro.DiaOperativo;
import co.edu.uam.parqueadero.dominio.excepciones.TarifaNoConfiguradaException;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.Tarifa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCobros;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioTarifas;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Caso de uso F-03: genera el cobro del día cuando un vehículo ingresa.
 * <ul>
 *     <li>RN-05: un solo cobro por placa, sede y día operativo; un reingreso devuelve el cobro existente.</li>
 *     <li>RN-04: la tarifa es la de la franja del primer ingreso del día operativo.</li>
 *     <li>RN-01: si la tarifa vale $0 (moto), no se genera cobro.</li>
 *     <li>RN-07: el cobro guarda la tarifa y el valor con que se calculó.</li>
 * </ul>
 */
public class GenerarCobroServicio {

    private final RepositorioTarifas tarifas;
    private final RepositorioCobros cobros;

    /**
     * Crea el servicio.
     *
     * @param tarifas puerto de tarifas
     * @param cobros puerto de cobros
     */
    public GenerarCobroServicio(RepositorioTarifas tarifas, RepositorioCobros cobros) {
        this.tarifas = tarifas;
        this.cobros = cobros;
    }

    /**
     * {@return el cobro del día operativo, o vacío si la tarifa es $0}
     *
     * @param sedeId identificador de la sede
     * @param placa placa del vehículo
     * @param tipo tipo de vehículo
     * @param ingreso momento del ingreso
     */
    public Optional<Cobro> generarParaIngreso(Long sedeId, Placa placa, TipoVehiculo tipo, LocalDateTime ingreso) {
        Optional<Cobro> delDia = cobros.buscar(placa, sedeId, DiaOperativo.de(ingreso));
        if (delDia.isPresent()) {
            return delDia;
        }

        Tarifa tarifa = tarifas.buscarPorHora(sedeId, tipo, ingreso.toLocalTime())
                .orElseThrow(() -> new TarifaNoConfiguradaException(tipo, ingreso.toLocalTime()));
        if (tarifa.valor().signum() == 0) {
            return Optional.empty();
        }

        return Optional.of(cobros.guardar(Cobro.pendiente(placa, sedeId, tarifa.id(), tarifa.valor(), ingreso)));
    }
}
