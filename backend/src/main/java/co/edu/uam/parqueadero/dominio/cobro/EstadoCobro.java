package co.edu.uam.parqueadero.dominio.cobro;

import co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException;

/**
 * Patrón State: cada estado del cobro decide qué transiciones permite y si el vehículo puede salir.
 * Ciclo de vida: Pendiente → Pagado → Vencido, o Pendiente → Anulado.
 * Una transición no permitida lanza {@link TransicionCobroInvalidaException}. Las reglas de negocio no preguntan
 * por el estado con if/switch: delegan en él (el único switch traduce el nombre guardado en la base de datos).
 */
public sealed interface EstadoCobro
        permits EstadoCobro.Pendiente, EstadoCobro.Pagado, EstadoCobro.Vencido, EstadoCobro.Anulado {

    /** Cobro recién generado, sin pagar. */
    Pendiente PENDIENTE = new Pendiente();
    /** Cobro pagado con pase vigente. */
    Pagado PAGADO = new Pagado();
    /** Cobro pagado cuyo pase ya venció. */
    Vencido VENCIDO = new Vencido();
    /** Cobro anulado por el administrador. */
    Anulado ANULADO = new Anulado();

    /**
     * Nombre con el que se guarda en la base de datos (CHECK de la tabla cobro).
     *
     * @return nombre del estado
     */
    String nombre();

    /**
     * RN-06: la barrera abre si el cobro del día está pagado o no existe.
     *
     * @return {@code true} si el vehículo puede salir
     */
    boolean permiteSalida();

    /**
     * Transición al pagar.
     *
     * @return el nuevo estado
     * @throws TransicionCobroInvalidaException si este estado no se puede pagar
     */
    default EstadoCobro pagar() {
        throw new TransicionCobroInvalidaException(nombre(), "pagar");
    }

    /**
     * Transición cuando vence el pase.
     *
     * @return el nuevo estado
     * @throws TransicionCobroInvalidaException si este estado no puede vencer
     */
    default EstadoCobro vencer() {
        throw new TransicionCobroInvalidaException(nombre(), "vencer");
    }

    /**
     * Transición al anular.
     *
     * @return el nuevo estado
     * @throws TransicionCobroInvalidaException si este estado no se puede anular
     */
    default EstadoCobro anular() {
        throw new TransicionCobroInvalidaException(nombre(), "anular");
    }

    /**
     * Traduce el nombre guardado en la base de datos al estado correspondiente.
     *
     * @param nombre nombre del estado
     * @return el estado
     * @throws IllegalArgumentException si el nombre no corresponde a ningún estado
     */
    static EstadoCobro desdeNombre(String nombre) {
        return switch (nombre) {
            case "PENDIENTE" -> PENDIENTE;
            case "PAGADO" -> PAGADO;
            case "VENCIDO" -> VENCIDO;
            case "ANULADO" -> ANULADO;
            default -> throw new IllegalArgumentException("Estado de cobro desconocido: " + nombre);
        };
    }

    /** Recién generado: se puede pagar o anular; el vehículo no puede salir. */
    final class Pendiente implements EstadoCobro {
        private Pendiente() {
        }

        @Override

        public String nombre() {
            return "PENDIENTE";
        }

        @Override

        public boolean permiteSalida() {
            return false;
        }

        @Override
        public EstadoCobro pagar() {
            return PAGADO;
        }

        @Override
        public EstadoCobro anular() {
            return ANULADO;
        }
    }

    /** Pagado: deja un pase vigente hasta el fin del día operativo (RN-03); luego vence. */
    final class Pagado implements EstadoCobro {
        private Pagado() {
        }

        @Override

        public String nombre() {
            return "PAGADO";
        }

        @Override

        public boolean permiteSalida() {
            return true;
        }

        @Override
        public EstadoCobro vencer() {
            return VENCIDO;
        }
    }

    /** El pase del día ya terminó. Estado final. */
    final class Vencido implements EstadoCobro {
        private Vencido() {
        }

        @Override

        public String nombre() {
            return "VENCIDO";
        }

        @Override

        public boolean permiteSalida() {
            return false;
        }
    }

    /** Anulado por el operador: equivale a no tener cobro, así que no bloquea la salida. Estado final. */
    final class Anulado implements EstadoCobro {
        private Anulado() {
        }

        @Override

        public String nombre() {
            return "ANULADO";
        }

        @Override

        public boolean permiteSalida() {
            return true;
        }
    }
}
