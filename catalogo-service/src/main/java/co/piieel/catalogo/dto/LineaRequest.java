package co.piieel.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LineaRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 60) String nombre,
        @Size(max = 300) String descripcion) {
}
