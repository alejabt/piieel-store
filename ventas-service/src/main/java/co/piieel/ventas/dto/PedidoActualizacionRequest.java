package co.piieel.ventas.dto;

import co.piieel.ventas.entity.TipoPedido;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos del pedido que se pueden corregir. Las prendas no: si cambian, se cancela y se hace otro.
 *
 * @param tipo      ENCARGO convierte un pedido pendiente cuyo stock se agotó; null lo deja igual
 * @param descuento descuento total del pedido en pesos
 */
public record PedidoActualizacionRequest(
        TipoPedido tipo,
        @NotNull(message = "El descuento es obligatorio")
        @DecimalMin(value = "0", message = "El descuento no puede ser negativo") BigDecimal descuento,
        @NotNull(message = "El valor del bordado es obligatorio")
        @DecimalMin(value = "0", message = "El valor del bordado no puede ser negativo") BigDecimal valorBordado,
        LocalDate fechaEntregaEstimada,
        @Size(max = 60) String guiaEnvio,
        @Size(max = 80) String ciudadEnvio,
        @Size(max = 200) String direccionEnvio) {
}
