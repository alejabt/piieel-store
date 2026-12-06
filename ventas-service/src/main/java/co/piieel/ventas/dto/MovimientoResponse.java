package co.piieel.ventas.dto;

import co.piieel.ventas.entity.CategoriaMovimiento;
import co.piieel.ventas.entity.MedioCaja;
import co.piieel.ventas.entity.MovimientoCaja;
import co.piieel.ventas.entity.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** @param pagoId si tiene valor, el movimiento viene de un pedido y no se puede borrar */
public record MovimientoResponse(Long id, TipoMovimiento tipo, CategoriaMovimiento categoria, MedioCaja medio,
                                 String concepto, BigDecimal valor, LocalDateTime fecha, Long pagoId) {

    public static MovimientoResponse de(MovimientoCaja m) {
        return new MovimientoResponse(m.getId(), m.getTipo(), m.getCategoria(), m.getMedio(), m.getConcepto(),
                m.getValor(), m.getFecha(), m.getPago() == null ? null : m.getPago().getId());
    }
}
