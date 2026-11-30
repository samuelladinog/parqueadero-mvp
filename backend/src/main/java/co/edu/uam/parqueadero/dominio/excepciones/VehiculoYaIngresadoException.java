package co.edu.uam.parqueadero.dominio.excepciones;

import co.edu.uam.parqueadero.dominio.modelo.Placa;

/** La placa ya tiene un ingreso sin salida en la sede: volver a registrarla ocuparía un segundo cupo. */
public class VehiculoYaIngresadoException extends ExcepcionDeDominio {

    /**
     * Crea la excepción.
     *
     * @param placa placa del vehículo que ya está dentro
     */
    public VehiculoYaIngresadoException(Placa placa) {
        super("El vehículo " + placa.valor() + " ya está dentro del parqueadero; registre primero su salida");
    }
}
