package co.piieel.ventas.dto;

import co.piieel.ventas.entity.MedioPago;
import co.piieel.ventas.entity.Pago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(Long id, BigDecimal valor, MedioPago medio, LocalDateTime fecha) {

    public static PagoResponse de(Pago p) {
        return new PagoResponse(p.getId(), p.getValor(), p.getMedio(), p.getFecha());
    }
}
