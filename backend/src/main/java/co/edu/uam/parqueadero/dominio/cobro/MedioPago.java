package co.edu.uam.parqueadero.dominio.cobro;

/**
 * Medios de pago. El MVP registra efectivo desde la caja; una pasarela en sandbox sería otro valor
 * con su propio adaptador, sin cambiar el caso de uso.
 */
public enum MedioPago {
    /** Pago en efectivo registrado en la caja del operador. */
    EFECTIVO
}
