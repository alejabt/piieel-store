package co.piieel.web.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Respuestas de ventas-service que usa la web. */
public interface Ventas {

    record Cliente(Long id, String nombre, String telefono, String tipo, String empresa, String ciudad,
                   String direccion, BigDecimal saldoFavor) {
    }

    record PedidoCreado(Long id, String codigo, String tipo, BigDecimal total, BigDecimal abonoMinimo,
                        String enlaceWhatsapp) implements Serializable {
    }

    record PedidoResumen(Long id, String codigo, String clienteNombre, String clienteTelefono, String tipo,
                         String canal, String estado, int unidades, BigDecimal total, BigDecimal saldo,
                         LocalDateTime fecha, LocalDate fechaLimiteSeparado, LocalDate fechaEntregaEstimada) {
    }

    record Detalle(Long id, Long varianteId, String productoNombre, String talla, String color, String descripcion,
                   int cantidad, BigDecimal precioUnitario, BigDecimal costoUnitario, String personalizacion,
                   boolean porEncargo) {
    }

    record Pago(Long id, BigDecimal valor, String medio, LocalDateTime fecha) {
    }

    record Pedido(Long id, String codigo, Cliente cliente, String tipo, String canal, String estado,
                  List<String> estadosSiguientes, String modalidad, BigDecimal subtotal, BigDecimal descuento,
                  BigDecimal valorBordado, BigDecimal total, BigDecimal abonado, BigDecimal saldo,
                  BigDecimal abonoMinimo, LocalDateTime fecha, LocalDate fechaLimiteSeparado,
                  LocalDate fechaEntregaEstimada, String guiaEnvio, String ciudadEnvio, String direccionEnvio,
                  List<Detalle> detalles, List<Pago> pagos) {
    }

    record Movimiento(Long id, String tipo, String categoria, String medio, String concepto, BigDecimal valor,
                      LocalDateTime fecha, Long pagoId) {
    }

    record ResumenCaja(String mes, BigDecimal saldoTotal, BigDecimal saldoEfectivo, BigDecimal saldoBancolombia,
                       BigDecimal ingresosMes, BigDecimal egresosMes) {
    }

    record MasVendido(String producto, int unidades) {
    }

    record StockBajo(Long varianteId, String producto, String color, String talla, int stock, int stockMinimo) {
    }

    record Panel(BigDecimal ventasDia, BigDecimal ventasMes, BigDecimal gananciaMes, int unidadesSinCosto,
                 long pedidosPendientes, List<MasVendido> masVendidos, List<PedidoResumen> separadosPorVencer,
                 List<StockBajo> stockBajo, boolean stockBajoDisponible) {
    }
}
