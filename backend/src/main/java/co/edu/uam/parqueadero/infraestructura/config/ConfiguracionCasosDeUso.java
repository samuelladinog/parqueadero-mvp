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
                                                             Clock reloj, ControlCupos controlCupos,
                                                             ConsultaEventos historial, BloqueoDePlaca bloqueo) {
        return new RegistrarIngresoServicio(clasificador, sedes, eventos, generarCobro, reloj, controlCupos,
                historial, bloqueo);
    }

    @Bean
    public ConsultarCobroServicio consultarCobroServicio(RepositorioCobros cobros, Clock reloj) {
        return new ConsultarCobroServicio(cobros, reloj);
    }

    /** El carril de salida recibe solo la consulta de cobros, no el repositorio completo. */
    @Bean
    public RegistrarSalidaServicio registrarSalidaServicio(ClasificadorVehiculo clasificador, RepositorioSedes sedes,
                                                           ConsultaCobros cobros, RepositorioEventos eventos,
                                                           ConsultaEventos historial, ControlCupos controlCupos,
                                                           Clock reloj, BloqueoDePlaca bloqueo) {
        return new RegistrarSalidaServicio(clasificador, sedes, cobros, eventos, historial, controlCupos, reloj,
                bloqueo);
    }

    @Bean
    public RegistrarPagoServicio registrarPagoServicio(RepositorioCobros cobros, RepositorioPagos pagos,
                                                       Clock reloj) {
        return new RegistrarPagoServicio(cobros, pagos, reloj);
    }
}
