package co.edu.uam.parqueadero.dominio.modelo;

import co.edu.uam.parqueadero.dominio.excepciones.PlacaInvalidaException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Objeto de valor: una placa siempre está normalizada (mayúsculas, sin espacios ni guiones).
 * Dos placas son iguales si su valor normalizado es igual, por eso "abc-123" y "ABC 123" son la misma.
 *
 * @param valor texto normalizado de la placa
 */
public record Placa(String valor) {

    private static final Pattern SEPARADORES = Pattern.compile("[\\s-]");
    private static final Pattern ALFANUMERICO = Pattern.compile("[A-Z0-9]+");

    /** Normaliza el valor y valida el formato colombiano. */
    public Placa {
        valor = normalizar(valor);
        if (valor.isEmpty()) {
            throw new PlacaInvalidaException("La placa no puede estar vacía");
        }
        if (!ALFANUMERICO.matcher(valor).matches()) {
            throw new PlacaInvalidaException("La placa solo puede tener letras y números: " + valor);
        }
    }

    /**
     * Normaliza el texto (mayúsculas, sin espacios ni guiones) y valida el formato colombiano.
     *
     * @param texto placa leída o digitada
     * @return la placa normalizada
     * @throws PlacaInvalidaException si está vacía o el formato no es válido
     */
    public static Placa de(String texto) {
        return new Placa(texto);
    }

    /**
     * Aplica la misma normalización sin validar; sirve para comparar textos leídos que aún no son placas.
     *
     * @param texto texto de la placa
     * @return el texto en mayúsculas, sin espacios ni guiones
     */
    public static String normalizar(String texto) {
        return texto == null ? "" : SEPARADORES.matcher(texto).replaceAll("").toUpperCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return valor;
    }
}
