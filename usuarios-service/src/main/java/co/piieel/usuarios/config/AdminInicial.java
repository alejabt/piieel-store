package co.piieel.usuarios.config;

import co.piieel.usuarios.dto.UsuarioRequest;
import co.piieel.usuarios.entity.Rol;
import co.piieel.usuarios.repository.UsuarioRepository;
import co.piieel.usuarios.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Crea el primer administrador con los datos del archivo .env, solo si todavía no hay ninguno. */
@Component
public class AdminInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioRepository usuarios;
    private final UsuarioService servicio;
    private final String email;
    private final String password;

    public AdminInicial(UsuarioRepository usuarios, UsuarioService servicio,
                        @Value("${piieel.admin.email}") String email,
                        @Value("${piieel.admin.password}") String password) {
        this.usuarios = usuarios;
        this.servicio = servicio;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!usuarios.existsByRol(Rol.ADMIN)) {
            servicio.crear(new UsuarioRequest("Administradora", email, password, Rol.ADMIN, true));
            log.info("Administrador inicial creado: {}", email);
        }
    }
}
