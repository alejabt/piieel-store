package co.piieel.ventas.service.impl;

import co.piieel.ventas.catalogo.CatalogoService;
import co.piieel.ventas.catalogo.VarianteCatalogo;
import co.piieel.ventas.dto.CambioEstadoRequest;
import co.piieel.ventas.dto.ClienteRequest;
import co.piieel.ventas.dto.ItemPedidoRequest;
import co.piieel.ventas.dto.PagoRequest;
import co.piieel.ventas.dto.PedidoCreadoResponse;
import co.piieel.ventas.dto.PedidoRequest;
import co.piieel.ventas.entity.Canal;
import co.piieel.ventas.entity.Cliente;
import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.MedioPago;
import co.piieel.ventas.entity.ModalidadPago;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.entity.TipoPedido;
import co.piieel.ventas.exception.ConflictoException;
import co.piieel.ventas.repository.ClienteRepository;
import co.piieel.ventas.repository.PagoRepository;
import co.piieel.ventas.repository.PedidoRepository;
import co.piieel.ventas.service.CajaService;
import co.piieel.ventas.service.ClienteService;
import co.piieel.ventas.service.InventarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PedidoServiceImplTest {

    private static final ClienteRequest ANA = new ClienteRequest("Ana", "+57 302 000 0000", null, null, "Cali", "Calle 1");

    private final PedidoRepository pedidos = mock(PedidoRepository.class);
    private final PagoRepository pagos = mock(PagoRepository.class);
    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final ClienteService clienteService = mock(ClienteService.class);
    private final CatalogoService catalogo = mock(CatalogoService.class);
    private final InventarioService inventario = mock(InventarioService.class);
    private final CajaService caja = mock(CajaService.class);
    private final PedidoServiceImpl servicio = new PedidoServiceImpl(pedidos, pagos, clientes, clienteService,
            catalogo, inventario, caja, new MensajeWhatsappImpl("573000000000"));

    @BeforeEach
    void preparar() {
        when(clienteService.obtenerOCrear(any())).thenReturn(new Cliente());
        when(pagos.save(any())).thenAnswer(i -> i.getArgument(0));
        when(catalogo.variante(1L)).thenReturn(prenda("180000", "171000", 1));
    }

    @Test
    void usaElPrecioDelCatalogoYAplicaElDescuento() {
        PedidoCreadoResponse creado = crear(1, false);
        assertThat(creado.subtotal()).isEqualByComparingTo("180000");
        assertThat(creado.total()).isEqualByComparingTo("171000");
        assertThat(creado.tipo()).isEqualTo(TipoPedido.STOCK);
        assertThat(creado.enlaceWhatsapp()).startsWith("https://wa.me/573000000000?text=").contains("%24171.000");
        verify(inventario, never()).reservar(any());
    }

    @Test
    void sinStockSuficienteQuedaPorEncargo() {
        assertThat(crear(2, false).tipo()).isEqualTo(TipoPedido.ENCARGO);
    }

    @Test
    void soloElPersonalPuedeDarDescuentos() {
        assertThat(crear(1, false).total()).isEqualByComparingTo("171000");
        assertThat(crear(1, true).total()).isEqualByComparingTo("166000"); // -10.000 de rebaja y +5.000 de bordado
    }

    @Test
    void separarExigeLaMitadYReservaElStock() {
        Pedido pedido = pedidoDe("200000");
        assertThatThrownBy(() -> pagar("99999")).isInstanceOf(ConflictoException.class).hasMessageContaining("$100.000");
        pagar("100000");
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.SEPARADO);
        assertThat(pedido.getFechaLimiteSeparado()).isEqualTo(LocalDate.now().plusDays(30));
        verify(inventario).reservar(pedido);

        assertThatThrownBy(() -> pagar("100001")).isInstanceOf(ConflictoException.class);
        pagar("100000");
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PAGADO);
        verify(inventario).reservar(pedido); // no se reserva dos veces
    }

    @Test
    void cancelarDevuelveElStockYDejaSaldoAFavor() {
        Pedido pedido = pedidoDe("200000");
        pagar("120000");
        cambiarA(EstadoPedido.CANCELADO);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.CANCELADO);
        verify(inventario).liberar(pedido);
        ArgumentCaptor<BigDecimal> saldo = ArgumentCaptor.forClass(BigDecimal.class);
        verify(clientes).cambiarSaldo(any(), saldo.capture());
        assertThat(saldo.getValue()).isEqualByComparingTo("120000");
    }

    @Test
    void noSePuedenSaltarEstados() {
        pedidoDe("200000");
        assertThatThrownBy(() -> cambiarA(EstadoPedido.ENVIADO)).isInstanceOf(ConflictoException.class);
        assertThatThrownBy(() -> cambiarA(EstadoPedido.SEPARADO)).hasMessageContaining("abono");
        assertThatThrownBy(() -> cambiarA(EstadoPedido.PAGADO)).hasMessageContaining("falta por pagar");
    }

    private PedidoCreadoResponse crear(int cantidad, boolean personal) {
        return servicio.crear(new PedidoRequest(ANA, Canal.WEB, ModalidadPago.COMPLETO,
                List.of(new ItemPedidoRequest(1L, cantidad, null, null)),
                new BigDecimal("10000"), new BigDecimal("5000"), null), personal);
    }

    private Pedido pedidoDe(String total) {
        Pedido pedido = new Pedido();
        pedido.setCliente(new Cliente());
        pedido.setSubtotal(new BigDecimal(total));
        pedido.recalcularTotal();
        when(pedidos.buscarParaModificar(9L)).thenReturn(Optional.of(pedido));
        return pedido;
    }

    private void pagar(String valor) {
        servicio.registrarPago(9L, new PagoRequest(new BigDecimal(valor), MedioPago.EFECTIVO));
    }

    private void cambiarA(EstadoPedido estado) {
        servicio.cambiarEstado(9L, new CambioEstadoRequest(estado, null));
    }

    private static VarianteCatalogo prenda(String precio, String precioFinal, int stock) {
        return new VarianteCatalogo(1L, "Aura", true, "S", "Negro", "Negro elegante", "CONJUNTO", "ESTANDAR", "MUJER",
                new BigDecimal(precio), new BigDecimal(precioFinal), null, stock, 1);
    }
}
