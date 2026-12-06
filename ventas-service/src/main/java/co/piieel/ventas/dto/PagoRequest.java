package co.piieel.ventas.dto;

import co.piieel.ventas.entity.MedioPago;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PagoRequest(
        @NotNull(message = "El valor es obligatorio")
        @Positive(message = "El valor debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2, message = "El valor no es válido") BigDecimal valor,
        @NotNull(message = "El medio de pago es obligatorio") MedioPago medio) {
}
