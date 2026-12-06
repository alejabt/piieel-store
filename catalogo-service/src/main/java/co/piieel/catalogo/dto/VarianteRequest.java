package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Si no se envía aplicaDescuento, la prenda lleva el descuento de su producto.
 * En un CONJUNTO, si falta una de las dos tallas se usa la misma para ambas piezas.
 * En BLUSA solo cuenta tallaBlusaId y en PANTALON solo tallaPantalonId.
 */
public record VarianteRequest(
        @NotNull(message = "El producto es obligatorio") Long productoId,
        Long tallaBlusaId,
        Long tallaPantalonId,
        @NotBlank(message = "El color es obligatorio") @Size(max = 60) String color,
        @Size(max = 200) String descripcion,
        @NotNull(message = "La pieza es obligatoria") Pieza pieza,
        @NotNull(message = "La tela es obligatoria") Tela tela,
        @NotNull(message = "El género es obligatorio") Genero genero,
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que cero") BigDecimal precio,
        Boolean aplicaDescuento,
        @DecimalMin(value = "0", message = "El costo no puede ser negativo") BigDecimal costo,
        @NotNull(message = "El origen es obligatorio") Origen origen,
        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo") Integer stock,
        @NotNull(message = "El stock mínimo es obligatorio")
        @PositiveOrZero(message = "El stock mínimo no puede ser negativo") Integer stockMinimo) {
}
