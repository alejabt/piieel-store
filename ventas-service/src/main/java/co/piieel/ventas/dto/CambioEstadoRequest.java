package co.piieel.ventas.dto;

import co.piieel.ventas.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param guiaEnvio número de guía de Interrapidísimo, al pasar a ENVIADO */
public record CambioEstadoRequest(
        @NotNull(message = "El estado es obligatorio") EstadoPedido estado,
        @Size(max = 60) String guiaEnvio) {
}
