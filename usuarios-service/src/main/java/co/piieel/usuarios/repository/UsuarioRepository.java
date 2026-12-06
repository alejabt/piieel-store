package co.piieel.usuarios.repository;

import co.piieel.usuarios.entity.Rol;
import co.piieel.usuarios.entity.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findAllByOrderByNombre();

    Optional<Usuario> findByEmail(String email);

    /** Bloquea la fila mientras dura el login, para que muchos intentos a la vez no se salten el límite. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.email = :email")
    Optional<Usuario> buscarParaLogin(String email);

    boolean existsByRol(Rol rol);

    boolean existsByRolAndActivoTrueAndIdNot(Rol rol, Long id);
}
