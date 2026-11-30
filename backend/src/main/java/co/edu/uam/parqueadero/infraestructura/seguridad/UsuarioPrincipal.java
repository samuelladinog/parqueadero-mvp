package co.edu.uam.parqueadero.infraestructura.seguridad;

import co.edu.uam.parqueadero.infraestructura.persistencia.UsuarioEntidad;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Datos que Spring Security conserva durante la peticion autenticada. */
public class UsuarioPrincipal implements UserDetails {

    /** Nombre visible. */
    private final String nombre;
    /** Correo de inicio de sesión. */
    private final String correo;
    /** Contraseña cifrada con BCrypt. */
    private final String passwordHash;
    /** ADMIN u OPERADOR. */
    private final String rol;
    /** Si puede iniciar sesión. */
    private final boolean activo;

    /**
     * Crea el usuario autenticado.
     *
     * @param usuario fila del usuario en la base de datos
     */
    public UsuarioPrincipal(UsuarioEntidad usuario) {
        this.nombre = usuario.getNombre();
        this.correo = usuario.getCorreo();
        this.passwordHash = usuario.getPasswordHash();
        this.rol = usuario.getRol();
        this.activo = usuario.isActivo();
    }

    /** {@return nombre visible} */
    public String getNombre() { return nombre; }
    /** {@return ADMIN u OPERADOR} */
    public String getRol() { return rol; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return correo; }

    @Override
    public boolean isEnabled() { return activo; }
}
