package co.piieel.ventas.dto;

import co.piieel.ventas.entity.TipoCliente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** @param tipo si no se envía, es PERSONA */
public record ClienteRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120) String nombre,
        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "\\+?[0-9 ()-]{7,20}", message = "El celular no es válido") String telefono,
        TipoCliente tipo,
        @Size(max = 120) String empresa,
        @Size(max = 80) String ciudad,
        @Size(max = 200) String direccion) {
}
