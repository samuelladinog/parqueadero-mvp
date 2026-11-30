package co.edu.uam.parqueadero.dominio.modelo;

/**
 * Sede del parqueadero. El umbral de confianza (0 a 100) es configurable por sede, sin cambiar código.
 *
 * @param id identificador
 * @param nombre nombre de la sede
 * @param umbralConfianza confianza mínima (0 a 100) para aceptar una lectura automática
 */
public record Sede(Long id, String nombre, double umbralConfianza) {

    /**
     *
     * Una lectura se registra sin intervención si alcanza el umbral. Las lecturas manuales ya fueron
     * validadas por el operador, así que no dependen del umbral (HU-03).
     *
     * @param lectura lectura de la placa
     * @return {@code true} si la lectura no necesita validación del operador
     */
    public boolean aceptaAutomaticamente(LecturaPlaca lectura) {
        return lectura.manual() || lectura.confianza() >= umbralConfianza;
    }
}
