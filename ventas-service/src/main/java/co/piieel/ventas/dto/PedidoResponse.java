package co.piieel.ventas.dto;

import co.piieel.ventas.entity.Canal;
import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.ModalidadPago;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.entity.TipoPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** @param estadosSiguientes a qué estados puede pasar el pedido desde el actual */
public record PedidoResponse(Long id, String codigo, ClienteResponse cliente, TipoPedido tipo, Canal canal,
                             EstadoPedido estado, List<EstadoPedido> estadosSiguientes, ModalidadPago modalidad,
                             BigDecimal subtotal, BigDecimal descuento, BigDecimal valorBordado, BigDecimal total,
                             BigDecimal abonado, BigDecimal saldo, BigDecimal abonoMinimo, LocalDateTime fecha,
                             LocalDate fechaLimiteSeparado, LocalDate fechaEntregaEstimada, String guiaEnvio,
                             String ciudadEnvio, String direccionEnvio, List<DetallePedidoResponse> detalles,
                             List<PagoResponse> pagos) {

    public static PedidoResponse de(Pedido p) {
        return new PedidoResponse(p.getId(), p.getCodigo(), ClienteResponse.de(p.getCliente()), p.getTipo(),
                p.getCanal(), p.getEstado(),
                Arrays.stream(EstadoPedido.values()).filter(p.getEstado()::puedePasarA).toList(),
                p.getModalidad(), p.getSubtotal(), p.getDescuento(), p.getValorBordado(), p.getTotal(),
                p.abonado(), p.saldo(), p.abonoMinimo(), p.getFecha(), p.getFechaLimiteSeparado(),
                p.getFechaEntregaEstimada(), p.getGuiaEnvio(), p.getCiudadEnvio(), p.getDireccionEnvio(),
                p.getDetalles().stream().map(DetallePedidoResponse::de).toList(),
                p.getPagos().stream().map(PagoResponse::de).toList());
    }
}
