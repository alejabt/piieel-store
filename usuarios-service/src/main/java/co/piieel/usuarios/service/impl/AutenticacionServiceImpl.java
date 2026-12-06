package co.piieel.usuarios.service.impl;

import co.piieel.usuarios.dto.LoginRequest;
import co.piieel.usuarios.dto.LoginResponse;
import co.piieel.usuarios.entity.Usuario;
import co.piieel.usuarios.exception.AccesoDenegadoException;
import co.piieel.usuarios.exception.CredencialesInvalidasException;
import co.piieel.usuarios.repository.UsuarioRepository;
import co.piieel.usuarios.service.AutenticacionService;
import co.piieel.usuarios.service.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class AutenticacionServiceImpl implements AutenticacionService {

    static final int MAX_INTENTOS = 5;
    static final int MINUTOS_BLOQUEO = 15;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final TokenService tokens;
    private final String hashFicticio;

    public AutenticacionServiceImpl(UsuarioRepository usuarios, PasswordEncoder codificador, TokenService tokens) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.tokens = tokens;
        this.hashFicticio = codificador.encode(UUID.randomUUID().toString());
    }

    @Override
    // Aunque el login falle, el intento fallido debe quedar guardado
    @Transactional(noRollbackFor = {CredencialesInvalidasException.class, AccesoDenegadoException.class})
    public LoginResponse login(LoginRequest datos) {
        String email = datos.email().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.buscarParaLogin(email).orElse(null);
        if (usuario == null) {
            // Tarda lo mismo que con un correo real, para no revelar cuáles existen
            codificador.matches(datos.password(), hashFicticio);
            throw new CredencialesInvalidasException();
        }
        if (usuario.estaBloqueado()) {
            throw bloqueada();
        }
        if (usuario.getBloqueadoHasta() != null) {
            usuario.desbloquear(); // el bloqueo ya venció: vuelve a tener todos los intentos
        }
        if (!codificador.matches(datos.password(), usuario.getPasswordHash())) {
            registrarFallo(usuario);
        }
        if (!usuario.isActivo()) {
            throw new AccesoDenegadoException("Tu usuario está desactivado. Habla con la administradora");
        }
        usuario.desbloquear();
        TokenService.Token token = tokens.generar(usuario);
        return new LoginResponse(token.valor(), "Bearer", token.expira(), usuario.getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol());
    }

    private static void registrarFallo(Usuario usuario) {
        usuario.setIntentosFallidos(usuario.getIntentosFallidos() + 1);
        if (usuario.getIntentosFallidos() >= MAX_INTENTOS) {
            usuario.setBloqueadoHasta(LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO));
            throw bloqueada();
        }
        throw new CredencialesInvalidasException();
    }

    private static AccesoDenegadoException bloqueada() {
        return new AccesoDenegadoException("Cuenta bloqueada por varios intentos fallidos. Intenta de nuevo en "
                + MINUTOS_BLOQUEO + " minutos");
    }
}
