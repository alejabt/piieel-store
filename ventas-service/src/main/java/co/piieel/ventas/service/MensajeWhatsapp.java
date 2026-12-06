package co.piieel.ventas.service;

import co.piieel.ventas.dto.PedidoRequest;
import co.piieel.ventas.entity.Pedido;

public interface MensajeWhatsapp {

    /** Enlace wa.me que abre un chat con la tienda y el resumen del pedido ya escrito. */
    String enlace(Pedido pedido, PedidoRequest datos);
}
