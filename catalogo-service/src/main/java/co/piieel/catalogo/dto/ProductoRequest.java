package co.piieel.catalogo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * @param precioDesde solo se usa mientras el producto no tenga variantes; después se calcula solo
 * @param activo      si no se envía, el producto queda activo
 */
public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Size(max = 1000) String descripcion,
        @DecimalMin(value = "0", message = "El precio no puede ser negativo") BigDecimal precioDesde,
        @Min(value = 0, message = "El descuento va de 0 a 100")
        @Max(value = 100, message = "El descuento va de 0 a 100") Integer descuentoPct,
        Boolean activo,
        @NotNull(message = "La línea es obligatoria") Long lineaId) {
}
