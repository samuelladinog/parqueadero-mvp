package co.edu.uam.parqueadero.infraestructura.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a los usuarios almacenados en PostgreSQL. */
public interface UsuarioRepositorio extends JpaRepository<UsuarioEntidad, Long> {
    /**
     * {@return el usuario, o vacío si no existe}
     *
     * @param correo correo del usuario
     */
    Optional<UsuarioEntidad> findByCorreo(String correo);
}
