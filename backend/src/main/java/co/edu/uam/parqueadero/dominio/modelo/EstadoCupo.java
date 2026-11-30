package co.edu.uam.parqueadero.dominio.modelo;

/** Estado de un cupo de parqueo. */
public enum EstadoCupo {
    /** Libre para un nuevo ingreso. */
    DISPONIBLE,
    /** Ocupado por un vehículo dentro del parqueadero. */
    OCUPADO,
    /** Fuera de servicio: no se asigna. */
    INACTIVO
}