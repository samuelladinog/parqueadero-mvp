package co.edu.uam.parqueadero.infraestructura.config;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobroServicio;
import co.edu.uam.parqueadero.aplicacion.GenerarCobroServicio;
import co.edu.uam.parqueadero.aplicacion.ControlCupos;
import co.edu.uam.parqueadero.aplicacion.RegistrarIngresoServicio;
import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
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

    /** Reloj de la operación. Se inyecta para que las pruebas puedan fijar la hora (día operativo, franjas). */
    @Bean
    public Clock reloj(@Value("${parqueadero.zona-horaria:America/Bogota}") String zonaHoraria) {
        return Clock.system(ZoneId.of(zonaHoraria));
    }

    @Bean
    public ClasificadorVehiculo clasificadorVehiculo() {
        return ClasificadorVehiculo.conReglasColombianas();
    }

    @Bean
    public GenerarCobroServicio generarCobroServicio(RepositorioTarifas tarifas, RepositorioCobros cobros) {
        return new GenerarCobroServicio(tarifas, cobros);
    }

    @Bean
    public RegistrarIngresoServicio registrarIngresoServicio(ClasificadorVehiculo clasificador,
                                                             RepositorioSedes sedes,
                                                             RepositorioEventos eventos,
                                                             GenerarCobroServicio generarCobro,
                                                             Clock reloj, ControlCupos controlCupos) {
        return new RegistrarIngresoServicio(clasificador, sedes, eventos, generarCobro, reloj, controlCupos);
    }

    @Bean
    public ConsultarCobroServicio consultarCobroServicio(RepositorioCobros cobros, Clock reloj) {
        return new ConsultarCobroServicio(cobros, reloj);
    }

    @Bean
    public RegistrarPagoServicio registrarPagoServicio(RepositorioCobros cobros, RepositorioPagos pagos,
                                                       Clock reloj) {
        return new RegistrarPagoServicio(cobros, pagos, reloj);
    }
}
