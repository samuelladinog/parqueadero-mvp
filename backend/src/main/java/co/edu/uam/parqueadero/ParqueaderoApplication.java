package co.edu.uam.parqueadero;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada del backend del Parqueadero MVP (Spring Boot). */
@SpringBootApplication
public class ParqueaderoApplication {

    /** Constructor de la aplicación; Spring Boot la instancia al arrancar. */
    public ParqueaderoApplication() {
    }

	/**
	 * Arranca la aplicación.
	 *
	 * @param args argumentos de la línea de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(ParqueaderoApplication.class, args);
	}

}
