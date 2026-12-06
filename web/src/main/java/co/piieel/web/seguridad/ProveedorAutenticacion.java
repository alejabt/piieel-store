package co.piieel.web.seguridad;

import co.piieel.web.api.ApiException;
import co.piieel.web.api.TiendaApi;
import co.piieel.web.dto.Usuarios;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

/** Valida el correo y la contraseña contra usuarios-service, a través del gateway. */
@Component
public class ProveedorAutenticacion implements AuthenticationProvider {

    private final TiendaApi api;

    public ProveedorAutenticacion(TiendaApi api) {
        this.api = api;
    }

    @Override
    public Authentication authenticate(Authentication intento) throws AuthenticationException {
        try {
            Usuarios.Login login = api.login(intento.getName(), String.valueOf(intento.getCredentials()));
            UsuarioSesion usuario = new UsuarioSesion(login.id(), login.nombre(), login.email(), login.rol(), login.token());
            return UsernamePasswordAuthenticationToken.authenticated(usuario, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + login.rol())));
        } catch (ApiException e) {
            throw switch (e.getEstado()) {
                case 400, 401 -> new BadCredentialsException("Correo o contraseña incorrectos");
                case 403 -> new LockedException(e.getMessage());
                default -> new AuthenticationServiceException(e.getMessage());
            };
        }
    }

    @Override
    public boolean supports(Class<?> tipo) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(tipo);
    }
}
