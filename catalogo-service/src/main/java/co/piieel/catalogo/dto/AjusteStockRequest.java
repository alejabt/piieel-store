package co.piieel.catalogo.dto;

import jakarta.validation.constraints.NotNull;

/** @param cambio unidades que entran (positivo) o salen (negativo) */
public record AjusteStockRequest(@NotNull(message = "El cambio es obligatorio") Integer cambio) {
}
