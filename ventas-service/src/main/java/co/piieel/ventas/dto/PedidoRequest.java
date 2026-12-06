package co.piieel.ventas.dto;

import co.piieel.ventas.entity.Canal;
import co.piieel.ventas.entity.ModalidadPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Los últimos tres datos solo se tienen en cuenta cuando el pedido lo crea el personal de la tienda.
 *
 * @param canal     si no se envía, es WEB
 * @param modalidad si no se envía, es COMPLETO
 * @param descuento rebaja adicional en pesos, aparte del descuento que ya tenga el producto
 */
public record PedidoRequest(
        @NotNull(message = "Faltan los datos de la clienta") @Valid ClienteRequest cliente,
        Canal canal,
        ModalidadPago modalidad,
        @NotEmpty(message = "El pedido no tiene prendas")
        @Size(max = 30, message = "Máximo 30 prendas distintas por pedido") List<@Valid ItemPedidoRequest> items,
        @DecimalMin(value = "0", message = "El descuento no puede ser negativo") BigDecimal descuento,
        @DecimalMin(value = "0", message = "El valor del bordado no puede ser negativo") BigDecimal valorBordado,
        LocalDate fechaEntregaEstimada) {
}
