package co.piieel.ventas.dto;

import co.piieel.ventas.entity.CategoriaMovimiento;
import co.piieel.ventas.entity.MedioCaja;
import co.piieel.ventas.entity.TipoMovimiento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** @param fecha si no se envía, es hoy */
public record MovimientoRequest(
        @NotNull(message = "El tipo es obligatorio") TipoMovimiento tipo,
        @NotNull(message = "La categoría es obligatoria") CategoriaMovimiento categoria,
        @NotNull(message = "El medio es obligatorio") MedioCaja medio,
        @NotBlank(message = "El concepto es obligatorio") @Size(max = 200) String concepto,
        @NotNull(message = "El valor es obligatorio")
        @Positive(message = "El valor debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2, message = "El valor no es válido") BigDecimal valor,
        @PastOrPresent(message = "La fecha no puede ser futura") LocalDate fecha) {
}
