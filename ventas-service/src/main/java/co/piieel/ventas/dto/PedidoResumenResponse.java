package co.piieel.ventas.dto;

import co.piieel.ventas.entity.Canal;
import co.piieel.ventas.entity.DetallePedido;
import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.entity.TipoPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PedidoResumenResponse(Long id, String codigo, String clienteNombre, String clienteTelefono,
                                    TipoPedido tipo, Canal canal, EstadoPedido estado, int unidades, BigDecimal total,
                                    BigDecimal saldo, LocalDateTime fecha, LocalDate fechaLimiteSeparado,
                                    LocalDate fechaEntregaEstimada) {

    public static PedidoResumenResponse de(Pedido p) {
        return new PedidoResumenResponse(p.getId(), p.getCodigo(), p.getCliente().getNombre(),
                p.getCliente().getTelefono(), p.getTipo(), p.getCanal(), p.getEstado(),
                p.getDetalles().stream().mapToInt(DetallePedido::getCantidad).sum(), p.getTotal(), p.saldo(),
                p.getFecha(), p.getFechaLimiteSeparado(), p.getFechaEntregaEstimada());
    }
}
