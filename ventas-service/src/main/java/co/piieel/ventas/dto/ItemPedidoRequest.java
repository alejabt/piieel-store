package co.piieel.ventas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * No lleva precio: siempre se toma del catálogo.
 *
 * @param talla opcional: la misma prenda en una talla que no está en inventario ("M", o "M-L" para blusa y
 *              pantalón distintos). Convierte el pedido en ENCARGO.
 */
public record ItemPedidoRequest(
        @NotNull(message = "La variante es obligatoria") Long varianteId,
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero")
        @Max(value = 50, message = "Para más de 50 unidades escríbenos por WhatsApp") Integer cantidad,
        @Pattern(regexp = "|[A-Za-z0-9]{1,10}(-[A-Za-z0-9]{1,10})?", message = "La talla no es válida") String talla,
        @Size(max = 200) String personalizacion) {
}
