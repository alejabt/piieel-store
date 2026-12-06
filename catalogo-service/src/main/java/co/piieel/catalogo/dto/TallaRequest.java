package co.piieel.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

public record TallaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9]{1,10}", message = "La talla solo lleva letras y números, máximo 10")
        String nombre,
        @NotNull(message = "El orden es obligatorio") @PositiveOrZero Integer orden) {
}
