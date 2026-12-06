package co.piieel.ventas.entity;

import java.util.EnumSet;
import java.util.Set;

/** PENDIENTE → SEPARADO → PAGADO → ENVIADO → ENTREGADO, o CANCELADO mientras no se haya despachado. */
public enum EstadoPedido {
    PENDIENTE, SEPARADO, PAGADO, ENVIADO, ENTREGADO, CANCELADO;

    /** Pedidos pagados por completo: los únicos que cuentan como venta en los reportes. */
    public static final Set<EstadoPedido> VENDIDOS = Set.of(PAGADO, ENVIADO, ENTREGADO);

    public boolean puedePasarA(EstadoPedido nuevo) {
        return siguientes().contains(nuevo);
    }

    private Set<EstadoPedido> siguientes() {
        return switch (this) {
            case PENDIENTE -> EnumSet.of(SEPARADO, PAGADO, CANCELADO);
            case SEPARADO -> EnumSet.of(PAGADO, CANCELADO);
            // Si la clienta recoge el pedido, pasa a ENTREGADO sin envío
            case PAGADO -> EnumSet.of(ENVIADO, ENTREGADO, CANCELADO);
            case ENVIADO -> EnumSet.of(ENTREGADO);
            case ENTREGADO, CANCELADO -> EnumSet.noneOf(EstadoPedido.class);
        };
    }

    /** Desde que se separa y hasta que se despacha, las prendas del pedido están descontadas del inventario. */
    public boolean tieneStockReservado() {
        return this == SEPARADO || this == PAGADO;
    }

    public boolean admitePagos() {
        return this == PENDIENTE || this == SEPARADO;
    }

    public boolean estaCerrado() {
        return this == ENTREGADO || this == CANCELADO;
    }
}
