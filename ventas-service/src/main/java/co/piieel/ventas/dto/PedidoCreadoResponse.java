package co.piieel.ventas.dto;

import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.entity.TipoPedido;

import java.math.BigDecimal;

/** Respuesta pública al crear un pedido. No incluye datos guardados de la clienta, porque cualquiera puede llamarla. */
public record PedidoCreadoResponse(Long id, String codigo, TipoPedido tipo, EstadoPedido estado, BigDecimal subtotal,
                                   BigDecimal descuento, BigDecimal valorBordado, BigDecimal total,
                                   BigDecimal abonoMinimo, String enlaceWhatsapp) {

    public static PedidoCreadoResponse de(Pedido p, String enlaceWhatsapp) {
        return new PedidoCreadoResponse(p.getId(), p.getCodigo(), p.getTipo(), p.getEstado(), p.getSubtotal(),
                p.getDescuento(), p.getValorBordado(), p.getTotal(), p.abonoMinimo(), enlaceWhatsapp);
    }
}
