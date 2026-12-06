package co.piieel.usuarios.service.impl;

import co.piieel.usuarios.dto.UsuarioRequest;
import co.piieel.usuarios.dto.UsuarioResponse;
import co.piieel.usuarios.entity.Rol;
import co.piieel.usuarios.entity.Usuario;
import co.piieel.usuarios.exception.ConflictoException;
import co.piieel.usuarios.exception.DatosInvalidosException;
import co.piieel.usuarios.exception.RecursoNoEncontradoException;
import co.piieel.usuarios.repository.UsuarioRepository;
import co.piieel.usuarios.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 50;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;

    public UsuarioServiceImpl(UsuarioRepository usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAllByOrderByNombre().stream().map(UsuarioResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return UsuarioResponse.de(obtener(id));
    }

    @Override
    public UsuarioResponse crear(UsuarioRequest datos) {
        if (!tienePassword(datos)) {
            throw new DatosInvalidosException("La contraseña es obligatoria");
        }
        return guardar(new Usuario(), datos);
    }

    @Override
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = obtener(id);
        boolean sigueSiendoAdmin = datos.rol() == Rol.ADMIN && !Boolean.FALSE.equals(datos.activo());
        if (!sigueSiendoAdmin) {
            exigirOtroAdmin(usuario);
        }
        return guardar(usuario, datos);
    }

    @Override
    public void eliminar(Long id) {
        Usuario usuario = obtener(id);
        exigirOtroAdmin(usuario);
        usuarios.delete(usuario);
    }

    private UsuarioResponse guardar(Usuario usuario, UsuarioRequest datos) {
        String email = datos.email().trim().toLowerCase(Locale.ROOT);
        usuarios.findByEmail(email)
                .filter(otro -> !otro.getId().equals(usuario.getId()))
                .ifPresent(otro -> {
                    throw new ConflictoException("Ya existe un usuario con el correo " + email);
                });
        usuario.setNombre(datos.nombre().trim());
        usuario.setEmail(email);
        usuario.setRol(datos.rol());
        usuario.setActivo(datos.activo() == null || datos.activo());
        if (tienePassword(datos)) {
            int largo = datos.password().length();
            if (largo < MIN_PASSWORD || largo > MAX_PASSWORD) {
                throw new DatosInvalidosException("La contraseña debe tener entre %d y %d caracteres"
                        .formatted(MIN_PASSWORD, MAX_PASSWORD));
            }
            usuario.setPasswordHash(codificador.encode(datos.password()));
            usuario.desbloquear();
        }
        return UsuarioResponse.de(usuarios.save(usuario));
    }

    /** Evita quedarse sin nadie que pueda administrar la tienda. */
    private void exigirOtroAdmin(Usuario usuario) {
        boolean esAdminActivo = usuario.getRol() == Rol.ADMIN && usuario.isActivo();
        if (esAdminActivo && !usuarios.existsByRolAndActivoTrueAndIdNot(Rol.ADMIN, usuario.getId())) {
            throw new ConflictoException("Debe quedar al menos un administrador activo");
        }
    }

    private static boolean tienePassword(UsuarioRequest datos) {
        return datos.password() != null && !datos.password().isBlank();
    }

    private Usuario obtener(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }
}
