package co.piieel.usuarios.dto;

import co.piieel.usuarios.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param password obligatoria al crear; al actualizar, vacía significa "no cambiarla" */
public record UsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido") @Size(max = 120) String email,
        String password,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        Boolean activo) {

    @Override
    public String toString() {
        return "UsuarioRequest[email=" + email + ", rol=" + rol + "]";
    }
}
