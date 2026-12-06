package co.piieel.ventas.service.impl;

import co.piieel.ventas.catalogo.CatalogoService;
import co.piieel.ventas.catalogo.VarianteCatalogo;
import co.piieel.ventas.dto.PanelResponse;
import co.piieel.ventas.dto.PanelResponse.MasVendido;
import co.piieel.ventas.dto.PanelResponse.StockBajo;
import co.piieel.ventas.dto.PedidoResumenResponse;
import co.piieel.ventas.entity.DetallePedido;
import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.exception.ServicioNoDisponibleException;
import co.piieel.ventas.repository.PedidoRepository;
import co.piieel.ventas.service.ReporteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private static final int DIAS_AVISO = 7;
    private static final int TOP_VENDIDOS = 5;

    private final PedidoRepository pedidos;
    private final CatalogoService catalogo;

    public ReporteServiceImpl(PedidoRepository pedidos, CatalogoService catalogo) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
    }

    @Override
    public PanelResponse panel() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioHoy = hoy.atStartOfDay();
        LocalDateTime finHoy = inicioHoy.plusDays(1);

        List<Pedido> mes = pedidos.vendidosEntre(EstadoPedido.VENDIDOS, hoy.withDayOfMonth(1).atStartOfDay(), finHoy);
        BigDecimal ventasMes = sumarTotales(mes);
        BigDecimal ventasDia = sumarTotales(pedidos.vendidosEntre(EstadoPedido.VENDIDOS, inicioHoy, finHoy));

        List<DetallePedido> prendas = mes.stream().flatMap(p -> p.getDetalles().stream()).toList();
        BigDecimal costos = prendas.stream()
                .filter(d -> d.getCostoUnitario() != null)
                .map(d -> d.getCostoUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int sinCosto = prendas.stream()
                .filter(d -> d.getCostoUnitario() == null)
                .mapToInt(DetallePedido::getCantidad).sum();

        List<PedidoResumenResponse> porVencer = pedidos
                .findByEstadoAndFechaLimiteSeparadoLessThanEqualOrderByFechaLimiteSeparado(
                        EstadoPedido.SEPARADO, hoy.plusDays(DIAS_AVISO))
                .stream().map(PedidoResumenResponse::de).toList();

        List<StockBajo> stockBajo = List.of();
        boolean catalogoDisponible = true;
        try {
            stockBajo = catalogo.stockBajo().stream().map(ReporteServiceImpl::convertir).toList();
        } catch (ServicioNoDisponibleException e) {
            catalogoDisponible = false; // el resto del panel sigue siendo útil sin el catálogo
        }
        return new PanelResponse(ventasDia, ventasMes, ventasMes.subtract(costos), sinCosto,
                pedidos.countByEstado(EstadoPedido.PENDIENTE), masVendidos(prendas), porVencer, stockBajo,
                catalogoDisponible);
    }

    private static List<MasVendido> masVendidos(List<DetallePedido> prendas) {
        return prendas.stream()
                .collect(Collectors.groupingBy(DetallePedido::getProductoNombre,
                        Collectors.summingInt(DetallePedido::getCantidad)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(TOP_VENDIDOS)
                .map(e -> new MasVendido(e.getKey(), e.getValue()))
                .toList();
    }

    private static BigDecimal sumarTotales(List<Pedido> lista) {
        return lista.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static StockBajo convertir(VarianteCatalogo v) {
        return new StockBajo(v.id(), v.productoNombre(), v.color(), v.talla(), v.stock(), v.stockMinimo());
    }
}
