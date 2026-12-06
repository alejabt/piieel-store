package co.piieel.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio") String email,
        @NotBlank(message = "La contraseña es obligatoria") String password) {

    /** Evita que la contraseña aparezca en un log. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
