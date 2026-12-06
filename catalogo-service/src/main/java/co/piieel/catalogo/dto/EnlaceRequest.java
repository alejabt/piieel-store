package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Destino;
import co.piieel.catalogo.entity.Plataforma;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** @param codigo opcional; si no se envía se genera uno */
public record EnlaceRequest(
        @Pattern(regexp = "|[A-Za-z0-9-]{3,40}",
                message = "El código lleva entre 3 y 40 letras, números o guiones") String codigo,
        @NotNull(message = "El producto es obligatorio") Long productoId,
        @NotNull(message = "La plataforma es obligatoria") Plataforma plataforma,
        @NotNull(message = "El destino es obligatorio") Destino destino,
        Boolean activo) {
}
