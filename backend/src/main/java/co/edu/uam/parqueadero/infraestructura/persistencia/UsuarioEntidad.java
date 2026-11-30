package co.edu.uam.parqueadero.infraestructura.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Representa la tabla usuario creada por Flyway en la migracion V1. */
@Entity
@Table(name = "usuario")
public class UsuarioEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "correo", nullable = false, unique = true, length = 150)
    private String correo;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "rol", nullable = false, length = 30)
    private String rol;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    /** Constructor requerido por JPA. */
    protected UsuarioEntidad() {
        // Requerido por JPA.
    }

    /**
     * Crea un usuario.
     *
     * @param nombre nombre visible
     * @param correo correo con el que inicia sesión
     * @param passwordHash contraseña cifrada con BCrypt
     * @param rol ADMIN u OPERADOR
     * @param activo si puede iniciar sesión
     */
    public UsuarioEntidad(String nombre, String correo, String passwordHash, String rol, boolean activo) {
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = activo;
    }

    /** {@return identificador del usuario} */
    public Long getId() { return id; }
    /** {@return nombre visible} */
    public String getNombre() { return nombre; }
    /** {@return correo de inicio de sesión} */
    public String getCorreo() { return correo; }
    /** {@return contraseña cifrada con BCrypt} */
    public String getPasswordHash() { return passwordHash; }
    /** {@return ADMIN u OPERADOR} */
    public String getRol() { return rol; }
    /** {@return {@code true} si puede iniciar sesión} */
    public boolean isActivo() { return activo; }
}
