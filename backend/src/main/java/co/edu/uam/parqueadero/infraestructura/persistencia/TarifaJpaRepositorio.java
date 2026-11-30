package co.edu.uam.parqueadero.infraestructura.persistencia;

import co.edu.uam.parqueadero.dominio.modelo.FranjaTarifaria;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data de la tabla {@code tarifa}. */
public interface TarifaJpaRepositorio extends JpaRepository<TarifaEntidad, Long> {
    /**
     * {@return tarifas activas de esa combinación}
     *
     * @param sedeId sede
     * @param tipoVehiculo tipo de vehículo
     * @param franja franja
     */
    List<TarifaEntidad> findBySedeIdAndTipoVehiculoAndFranjaAndActivaTrue(
            Long sedeId, TipoVehiculo tipoVehiculo, FranjaTarifaria franja);
    /**
     * {@return tarifas activas del tipo de vehículo}
     *
     * @param sedeId sede
     * @param tipoVehiculo tipo de vehículo
     */
    List<TarifaEntidad> findBySedeIdAndTipoVehiculoAndActivaTrue(Long sedeId, TipoVehiculo tipoVehiculo);
    /**
     * {@return tarifas de la sede ordenadas por tipo y franja}
     *
     * @param sedeId sede
     */
    List<TarifaEntidad> findBySedeIdOrderByTipoVehiculoAscFranjaAsc(Long sedeId);
}
