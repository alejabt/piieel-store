package co.piieel.usuarios.dto;

import co.piieel.usuarios.entity.Rol;
import co.piieel.usuarios.entity.Usuario;

public record UsuarioResponse(Long id, String nombre, String email, Rol rol, boolean activo, boolean bloqueado) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.isActivo(), u.estaBloqueado());
    }
}
