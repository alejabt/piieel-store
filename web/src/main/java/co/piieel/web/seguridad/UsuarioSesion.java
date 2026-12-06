package co.piieel.web.seguridad;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.Serializable;
import java.security.Principal;
import java.util.Optional;

/** Quien inició sesión en el panel. El token vive solo aquí, en la sesión del servidor; nunca llega al navegador. */
public record UsuarioSesion(Long id, String nombre, String email, String rol, String token)
        implements Principal, Serializable {

    public static Optional<UsuarioSesion> actual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioSesion usuario
                ? Optional.of(usuario) : Optional.empty();
    }

    @Override
    public String getName() {
        return email;
    }

    /** Sin el token, para que no termine en un log. */
    @Override
    public String toString() {
        return email + " (" + rol + ")";
    }
}
