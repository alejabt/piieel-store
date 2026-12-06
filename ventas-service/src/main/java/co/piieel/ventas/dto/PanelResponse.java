package co.piieel.ventas.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * @param gananciaMes          ventas del mes menos los costos conocidos
 * @param unidadesSinCosto     prendas vendidas en el mes cuyo costo no se registró: la ganancia real es menor
 * @param stockBajoDisponible  false si catálogo no respondió y por eso la lista está vacía
 */
public record PanelResponse(BigDecimal ventasDia, BigDecimal ventasMes, BigDecimal gananciaMes, int unidadesSinCosto,
                            long pedidosPendientes, List<MasVendido> masVendidos,
                            List<PedidoResumenResponse> separadosPorVencer, List<StockBajo> stockBajo,
                            boolean stockBajoDisponible) {

    public record MasVendido(String producto, int unidades) {
    }

    public record StockBajo(Long varianteId, String producto, String color, String talla, int stock, int stockMinimo) {
    }
}
