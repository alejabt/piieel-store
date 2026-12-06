package co.piieel.usuarios.service;

import co.piieel.usuarios.dto.UsuarioRequest;
import co.piieel.usuarios.dto.UsuarioResponse;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse buscar(Long id);

    UsuarioResponse crear(UsuarioRequest datos);

    /** También desbloquea la cuenta si se le asigna una contraseña nueva. */
    UsuarioResponse actualizar(Long id, UsuarioRequest datos);

    void eliminar(Long id);
}
