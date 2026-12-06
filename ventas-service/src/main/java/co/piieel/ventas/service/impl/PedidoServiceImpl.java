package co.piieel.ventas.service.impl;

import co.piieel.ventas.catalogo.CatalogoService;
import co.piieel.ventas.catalogo.VarianteCatalogo;
import co.piieel.ventas.dto.CambioEstadoRequest;
import co.piieel.ventas.dto.ItemPedidoRequest;
import co.piieel.ventas.dto.PagoRequest;
import co.piieel.ventas.dto.PedidoActualizacionRequest;
import co.piieel.ventas.dto.PedidoCreadoResponse;
import co.piieel.ventas.dto.PedidoRequest;
import co.piieel.ventas.dto.PedidoResponse;
import co.piieel.ventas.dto.PedidoResumenResponse;
import co.piieel.ventas.entity.Canal;
import co.piieel.ventas.entity.Cliente;
import co.piieel.ventas.entity.DetallePedido;
import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.MedioPago;
import co.piieel.ventas.entity.ModalidadPago;
import co.piieel.ventas.entity.Pago;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.entity.TipoPedido;
import co.piieel.ventas.exception.ConflictoException;
import co.piieel.ventas.exception.DatosInvalidosException;
import co.piieel.ventas.exception.RecursoNoEncontradoException;
import co.piieel.ventas.repository.ClienteRepository;
import co.piieel.ventas.repository.PagoRepository;
import co.piieel.ventas.repository.PedidoRepository;
import co.piieel.ventas.service.CajaService;
import co.piieel.ventas.service.ClienteService;
import co.piieel.ventas.service.InventarioService;
import co.piieel.ventas.service.MensajeWhatsapp;
import co.piieel.ventas.service.PedidoService;
import co.piieel.ventas.service.Pesos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class PedidoServiceImpl implements PedidoService {

    static final int DIAS_SEPARADO = 30;

    /** Canales que puede indicar la tienda web sin haber iniciado sesión. */
    private static final Set<Canal> CANALES_PUBLICOS = EnumSet.of(Canal.WEB, Canal.TIKTOK, Canal.INSTAGRAM);

    private final PedidoRepository pedidos;
    private final PagoRepository pagos;
    private final ClienteRepository clientes;
    private final ClienteService clienteService;
    private final CatalogoService catalogo;
    private final InventarioService inventario;
    private final CajaService caja;
    private final MensajeWhatsapp whatsapp;

    public PedidoServiceImpl(PedidoRepository pedidos, PagoRepository pagos, ClienteRepository clientes,
                             ClienteService clienteService, CatalogoService catalogo, InventarioService inventario,
                             CajaService caja, MensajeWhatsapp whatsapp) {
        this.pedidos = pedidos;
        this.pagos = pagos;
        this.clientes = clientes;
        this.clienteService = clienteService;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.caja = caja;
        this.whatsapp = whatsapp;
    }

    // ---------- crear ----------

    @Override
    public PedidoCreadoResponse crear(PedidoRequest datos, boolean personal) {
        Pedido pedido = new Pedido();
        pedido.setFecha(LocalDateTime.now());
        pedido.setCanal(elegirCanal(datos.canal(), personal));
        pedido.setModalidad(datos.modalidad() == null ? ModalidadPago.COMPLETO : datos.modalidad());
        agregarPrendas(pedido, datos.items());
        if (personal) {
            pedido.setDescuento(pedido.getDescuento().add(valorOCero(datos.descuento())));
            pedido.setValorBordado(valorOCero(datos.valorBordado()));
            pedido.setFechaEntregaEstimada(datos.fechaEntregaEstimada());
        }
        pedido.recalcularTotal();
        validarTotal(pedido);

        Cliente cliente = clienteService.obtenerOCrear(datos.cliente());
        pedido.setCliente(cliente);
        pedido.setCiudadEnvio(datos.cliente().ciudad());
        pedido.setDireccionEnvio(datos.cliente().direccion());

        pedidos.save(pedido);
        pedido.setCodigo("PED-%04d".formatted(pedido.getId()));
        return PedidoCreadoResponse.de(pedido, whatsapp.enlace(pedido, datos));
    }

    private static Canal elegirCanal(Canal canal, boolean personal) {
        if (canal == null) {
            return Canal.WEB;
        }
        return personal || CANALES_PUBLICOS.contains(canal) ? canal : Canal.WEB;
    }

    /** Consulta cada prenda en el catálogo: de ahí salen el precio, el costo y si hay stock. */
    private void agregarPrendas(Pedido pedido, List<ItemPedidoRequest> items) {
        // La misma prenda puede venir dos veces (con bordados distintos): el stock se reparte entre ambas
        Map<Long, Integer> disponible = new HashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descuento = BigDecimal.ZERO;

        for (ItemPedidoRequest item : items) {
            VarianteCatalogo prenda = consultar(item);
            if (!prenda.productoActivo()) {
                throw new ConflictoException(prenda.productoNombre() + " ya no está disponible");
            }
            boolean porEncargo = pideOtraTalla(item);
            if (!porEncargo) {
                int quedan = disponible.getOrDefault(prenda.id(), prenda.stock());
                porEncargo = quedan < item.cantidad();
                disponible.put(prenda.id(), porEncargo ? quedan : quedan - item.cantidad());
            }
            if (porEncargo) {
                pedido.setTipo(TipoPedido.ENCARGO);
            }
            pedido.agregarDetalle(crearDetalle(item, prenda, porEncargo));

            BigDecimal cantidad = BigDecimal.valueOf(item.cantidad());
            subtotal = subtotal.add(prenda.precio().multiply(cantidad));
            descuento = descuento.add(prenda.precio().subtract(prenda.precioFinal()).multiply(cantidad));
        }
        pedido.setSubtotal(subtotal);
        pedido.setDescuento(descuento);
    }

    private VarianteCatalogo consultar(ItemPedidoRequest item) {
        return pideOtraTalla(item)
                ? catalogo.encargo(item.varianteId(), item.talla())
                : catalogo.variante(item.varianteId());
    }

    private static boolean pideOtraTalla(ItemPedidoRequest item) {
        return item.talla() != null && !item.talla().isBlank();
    }

    private static DetallePedido crearDetalle(ItemPedidoRequest item, VarianteCatalogo prenda, boolean porEncargo) {
        DetallePedido detalle = new DetallePedido();
        detalle.setVarianteId(prenda.id());
        detalle.setProductoNombre(prenda.productoNombre());
        detalle.setTalla(prenda.talla());
        detalle.setColor(prenda.color());
        detalle.setDescripcion(describir(prenda));
        detalle.setCantidad(item.cantidad());
        detalle.setPrecioUnitario(prenda.precio());
        detalle.setCostoUnitario(prenda.costo());
        detalle.setPersonalizacion(item.personalizacion() == null || item.personalizacion().isBlank()
                ? null : item.personalizacion().trim());
        detalle.setPorEncargo(porEncargo);
        return detalle;
    }

    private static String describir(VarianteCatalogo prenda) {
        List<String> partes = new ArrayList<>();
        if (prenda.descripcion() != null && !prenda.descripcion().equalsIgnoreCase(prenda.color())) {
            partes.add(prenda.descripcion());
        }
        switch (prenda.pieza()) {
            case "BLUSA" -> partes.add("solo blusa");
            case "PANTALON" -> partes.add("solo pantalón");
            default -> { /* el conjunto es lo normal y no hace falta decirlo */ }
        }
        if ("PREMIUM".equals(prenda.tela())) {
            partes.add("tela premium");
        }
        if ("HOMBRE".equals(prenda.genero())) {
            partes.add("hombre");
        }
        return partes.isEmpty() ? null : String.join(", ", partes);
    }

    // ---------- consultar ----------

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResumenResponse> listar(EstadoPedido estado, LocalDate desde, LocalDate hasta) {
        return pedidos.filtrar(estado,
                        desde == null ? null : desde.atStartOfDay(),
                        hasta == null ? null : hasta.plusDays(1).atStartOfDay())
                .stream().map(PedidoResumenResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse buscar(Long id) {
        return PedidoResponse.de(pedidos.findById(id).orElseThrow(() -> noExiste(id)));
    }

    // ---------- modificar ----------

    @Override
    public PedidoResponse actualizar(Long id, PedidoActualizacionRequest datos) {
        Pedido pedido = obtenerParaModificar(id);
        if (pedido.getEstado().estaCerrado()) {
            throw new ConflictoException("El pedido está " + pedido.getEstado() + " y ya no se puede modificar");
        }
        boolean cambiaValor = pedido.getDescuento().compareTo(datos.descuento()) != 0
                || pedido.getValorBordado().compareTo(datos.valorBordado()) != 0;
        if (cambiaValor) {
            if (!pedido.getEstado().admitePagos()) {
                throw new ConflictoException("El pedido ya está pagado: no se puede cambiar su valor");
            }
            pedido.setDescuento(datos.descuento());
            pedido.setValorBordado(datos.valorBordado());
            pedido.recalcularTotal();
            validarTotal(pedido);
        }
        if (datos.tipo() != null && datos.tipo() != pedido.getTipo()) {
            cambiarTipo(pedido, datos.tipo());
        }
        pedido.setFechaEntregaEstimada(datos.fechaEntregaEstimada());
        pedido.setGuiaEnvio(datos.guiaEnvio());
        pedido.setCiudadEnvio(datos.ciudadEnvio());
        pedido.setDireccionEnvio(datos.direccionEnvio());
        if (cambiaValor && pedido.getEstado() == EstadoPedido.SEPARADO && pedido.saldo().signum() == 0) {
            pedido.setEstado(EstadoPedido.PAGADO); // con la rebaja, lo abonado ya cubre todo
        }
        return PedidoResponse.de(pedido);
    }

    /** Sirve cuando, entre el pedido y el abono, alguien más se llevó la última prenda. */
    private void cambiarTipo(Pedido pedido, TipoPedido tipo) {
        if (tipo != TipoPedido.ENCARGO || pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ConflictoException("Solo un pedido PENDIENTE de STOCK se puede pasar a ENCARGO");
        }
        Map<Long, Integer> disponible = new HashMap<>();
        boolean faltaAlguna = false;
        for (DetallePedido detalle : pedido.getDetalles()) {
            int quedan = disponible.computeIfAbsent(detalle.getVarianteId(), v -> catalogo.variante(v).stock());
            if (quedan < detalle.getCantidad()) {
                detalle.setPorEncargo(true);
                faltaAlguna = true;
            } else {
                disponible.put(detalle.getVarianteId(), quedan - detalle.getCantidad());
            }
        }
        if (!faltaAlguna) {
            throw new ConflictoException("Todavía hay stock de todas las prendas: no hace falta pasarlo a encargo");
        }
        pedido.setTipo(TipoPedido.ENCARGO);
    }

    @Override
    public PedidoResponse registrarPago(Long id, PagoRequest datos) {
        Pedido pedido = obtenerParaModificar(id);
        if (!pedido.getEstado().admitePagos()) {
            throw new ConflictoException("El pedido está " + pedido.getEstado() + " y no recibe pagos");
        }
        if (datos.valor().compareTo(pedido.saldo()) > 0) {
            throw new ConflictoException("El pago supera el saldo pendiente, que es " + Pesos.formato(pedido.saldo()));
        }
        BigDecimal abonado = pedido.abonado().add(datos.valor());
        if (pedido.getEstado() == EstadoPedido.PENDIENTE) {
            exigirAbonoMinimo(pedido, abonado);
        }
        if (datos.medio() == MedioPago.SALDO_FAVOR
                && clientes.cambiarSaldo(pedido.getCliente().getId(), datos.valor().negate()) == 0) {
            throw new ConflictoException("La clienta no tiene suficiente saldo a favor");
        }

        Pago pago = pagos.save(new Pago(pedido, datos.valor(), datos.medio(), LocalDateTime.now()));
        pedido.getPagos().add(pago);
        caja.registrarPago(pago);

        avanzar(pedido, pedido.saldo().signum() == 0 ? EstadoPedido.PAGADO : EstadoPedido.SEPARADO);
        return PedidoResponse.de(pedido);
    }

    @Override
    public PedidoResponse cambiarEstado(Long id, CambioEstadoRequest datos) {
        Pedido pedido = obtenerParaModificar(id);
        EstadoPedido nuevo = datos.estado();
        if (nuevo != pedido.getEstado()) {
            if (!pedido.getEstado().puedePasarA(nuevo)) {
                throw new ConflictoException("Un pedido " + pedido.getEstado() + " no puede pasar a " + nuevo);
            }
            switch (nuevo) {
                case SEPARADO -> exigirAbonoMinimo(pedido, pedido.abonado());
                case PAGADO -> exigirPagoCompleto(pedido);
                case CANCELADO -> devolver(pedido);
                default -> { /* ENVIADO y ENTREGADO no tienen más condiciones */ }
            }
            avanzar(pedido, nuevo);
        }
        if (nuevo == EstadoPedido.ENVIADO && datos.guiaEnvio() != null && !datos.guiaEnvio().isBlank()) {
            pedido.setGuiaEnvio(datos.guiaEnvio().trim());
        }
        return PedidoResponse.de(pedido);
    }

    @Override
    public void eliminar(Long id) {
        Pedido pedido = obtenerParaModificar(id);
        if (!pedido.getPagos().isEmpty()) {
            throw new ConflictoException("El pedido tiene pagos: cancélalo en vez de eliminarlo");
        }
        if (pedido.getEstado() != EstadoPedido.PENDIENTE && pedido.getEstado() != EstadoPedido.CANCELADO) {
            throw new ConflictoException("Solo se eliminan pedidos PENDIENTES o CANCELADOS");
        }
        pedidos.delete(pedido);
    }

    /** Cambia el estado y, la primera vez que el pedido queda en firme, descuenta el inventario. */
    private void avanzar(Pedido pedido, EstadoPedido nuevo) {
        EstadoPedido anterior = pedido.getEstado();
        pedido.setEstado(nuevo);
        if (anterior != EstadoPedido.PENDIENTE || !nuevo.tieneStockReservado()) {
            return;
        }
        if (nuevo == EstadoPedido.SEPARADO) {
            pedido.setFechaLimiteSeparado(LocalDate.now().plusDays(DIAS_SEPARADO));
        }
        inventario.reservar(pedido);
    }

    /** Al cancelar, las prendas vuelven al inventario y lo abonado queda como saldo a favor de la clienta. */
    private void devolver(Pedido pedido) {
        BigDecimal abonado = pedido.abonado();
        if (abonado.signum() > 0) {
            clientes.cambiarSaldo(pedido.getCliente().getId(), abonado);
        }
        if (pedido.getEstado().tieneStockReservado()) {
            inventario.liberar(pedido);
        }
    }

    private static void exigirAbonoMinimo(Pedido pedido, BigDecimal abonado) {
        if (abonado.compareTo(pedido.abonoMinimo()) < 0) {
            throw new ConflictoException("Para separar el pedido se necesita un abono de al menos "
                    + Pesos.formato(pedido.abonoMinimo()) + " (la mitad del total)");
        }
    }

    private static void exigirPagoCompleto(Pedido pedido) {
        if (pedido.saldo().signum() > 0) {
            throw new ConflictoException("Todavía falta por pagar " + Pesos.formato(pedido.saldo()));
        }
    }

    private static void validarTotal(Pedido pedido) {
        if (pedido.getTotal().signum() < 0) {
            throw new DatosInvalidosException("El descuento es mayor que el valor del pedido");
        }
        if (pedido.saldo().signum() < 0) {
            throw new ConflictoException("El total no puede ser menor que lo ya abonado: "
                    + Pesos.formato(pedido.abonado()));
        }
    }

    private static BigDecimal valorOCero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private Pedido obtenerParaModificar(Long id) {
        return pedidos.buscarParaModificar(id).orElseThrow(() -> noExiste(id));
    }

    private static RecursoNoEncontradoException noExiste(Long id) {
        return new RecursoNoEncontradoException("No existe el pedido con id " + id);
    }
}
