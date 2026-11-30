package co.edu.uam.parqueadero.infraestructura.config;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobroServicio;
import co.edu.uam.parqueadero.aplicacion.GenerarCobroServicio;
import co.edu.uam.parqueadero.aplicacion.ControlCupos;
import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarSalidaServicio;
import co.edu.uam.parqueadero.dominio.puertos.BloqueoDePlaca;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaCobros;
import co.edu.uam.parqueadero.dominio.puertos.ConsultaEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioPagos;
import co.edu.uam.parqueadero.dominio.clasificacion.ClasificadorVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCobros;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioEventos;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioSedes;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioTarifas;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Arma los casos de uso. El dominio y la aplicación no conocen Spring: aquí se conectan con los adaptadores.
 */
@Configuration
public class ConfiguracionCasosDeUso {

    /** Crea la configuración; Spring la instancia al arrancar. */
    public ConfiguracionCasosDeUso() {
    }

    /**
     * Reloj de la operación. Se inyecta para que las pruebas puedan fijar la hora (día operativo, franjas).
     *
     * @param zonaHoraria zona horaria de la sede (por defecto America/Bogota)
     * @return el reloj del sistema en esa zona
     */
    @Bean
    public Clock reloj(@Value("${parqueadero.zona-horaria:America/Bogota}") String zonaHoraria) {
        return Clock.system(ZoneId.of(zonaHoraria));
    }

    /** {@return clasificador con las reglas colombianas de carro y moto} */
    @Bean
    public ClasificadorVehiculo clasificadorVehiculo() {
        return ClasificadorVehiculo.conReglasColombianas();
    }

    /**
     * {@return caso de uso de generación del cobro}
     *
     * @param tarifas puerto de tarifas
     * @param cobros puerto de cobros
     */
    @Bean
    public GenerarCobroServicio generarCobroServicio(RepositorioTarifas tarifas, RepositorioCobros cobros) {
        return new GenerarCobroServicio(tarifas, cobros);
    }

    /**
     * {@return caso de uso de ingreso}
     *
     * @param clasificador clasificador de vehículos
     * @param sedes puerto de sedes
     * @param eventos puerto de eventos
     * @param generarCobro generación del cobro
     * @param reloj reloj de la operación
     * @param controlCupos control de cupos
     * @param historial lectura de eventos
     * @param bloqueo bloqueo por placa
     */
    @Bean
    public RegistrarIngresoServicio registrarIngresoServicio(ClasificadorVehiculo clasificador,
                                                             RepositorioSedes sedes,
                                                             RepositorioEventos eventos,
                                                             GenerarCobroServicio generarCobro,
                                                             Clock reloj, ControlCupos controlCupos,
                                                             ConsultaEventos historial, BloqueoDePlaca bloqueo) {
        return new RegistrarIngresoServicio(clasificador, sedes, eventos, generarCobro, reloj, controlCupos,
                historial, bloqueo);
    }

    /**
     * {@return consulta del cobro del día}
     *
     * @param cobros puerto de cobros
     * @param reloj reloj de la operación
     */
    @Bean
    public ConsultarCobroServicio consultarCobroServicio(RepositorioCobros cobros, Clock reloj) {
        return new ConsultarCobroServicio(cobros, reloj);
    }

    /**
     * El carril de salida recibe solo la consulta de cobros, no el repositorio completo.
     *
     * @param clasificador clasificador de vehículos
     * @param sedes puerto de sedes
     * @param cobros lectura de cobros
     * @param eventos puerto de eventos
     * @param historial lectura de eventos
     * @param bloqueo bloqueo por placa
     * @param controlCupos control de cupos
     * @param reloj reloj de la operación
     * @return caso de uso de salida
     */
    @Bean
    public RegistrarSalidaServicio registrarSalidaServicio(ClasificadorVehiculo clasificador, RepositorioSedes sedes,
                                                           ConsultaCobros cobros, RepositorioEventos eventos,
                                                           ConsultaEventos historial, ControlCupos controlCupos,
                                                           Clock reloj, BloqueoDePlaca bloqueo) {
        return new RegistrarSalidaServicio(clasificador, sedes, cobros, eventos, historial, controlCupos, reloj,
                bloqueo);
    }

    /**
     * {@return caso de uso de pago}
     *
     * @param cobros puerto de cobros
     * @param pagos puerto de pagos
     * @param reloj reloj de la operación
     */
    @Bean
    public RegistrarPagoServicio registrarPagoServicio(RepositorioCobros cobros, RepositorioPagos pagos,
                                                       Clock reloj) {
        return new RegistrarPagoServicio(cobros, pagos, reloj);
    }
}
