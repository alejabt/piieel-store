package co.piieel.catalogo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemStockRequest(
        @NotNull(message = "La variante es obligatoria") Long varianteId,
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero") Integer cantidad) {
}
