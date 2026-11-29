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

    Pendiente PENDIENTE = new Pendiente();
    Pagado PAGADO = new Pagado();
    Vencido VENCIDO = new Vencido();
    Anulado ANULADO = new Anulado();

    /** Nombre con el que se guarda en la base de datos (CHECK de la tabla cobro). */
    String nombre();

    /** RN-06: la barrera abre si el cobro del día está pagado o no existe. */
    boolean permiteSalida();

    default EstadoCobro pagar() {
        throw new TransicionCobroInvalidaException(nombre(), "pagar");
    }

    default EstadoCobro vencer() {
        throw new TransicionCobroInvalidaException(nombre(), "vencer");
    }

    default EstadoCobro anular() {
        throw new TransicionCobroInvalidaException(nombre(), "anular");
    }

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

        public String nombre() {
            return "PENDIENTE";
        }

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

        public String nombre() {
            return "PAGADO";
        }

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

        public String nombre() {
            return "VENCIDO";
        }

        public boolean permiteSalida() {
            return false;
        }
    }

    /** Anulado por el operador: equivale a no tener cobro, así que no bloquea la salida. Estado final. */
    final class Anulado implements EstadoCobro {
        private Anulado() {
        }

        public String nombre() {
            return "ANULADO";
        }

        public boolean permiteSalida() {
            return true;
        }
    }
}
