package co.piieel.web.carrito;

import co.piieel.web.api.ApiException;
import co.piieel.web.api.TiendaApi;
import co.piieel.web.dto.Catalogo;
import co.piieel.web.dto.Formularios;
import co.piieel.web.dto.Ventas;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CarritoService {

    private final TiendaApi api;
    private final Carrito carrito;

    public CarritoService(TiendaApi api, Carrito carrito) {
        this.api = api;
        this.carrito = carrito;
    }

    /** Agrega la prenda solo si todavía existe en el catálogo. */
    public void agregar(Long productoId, Long varianteId, String talla, int cantidad, String personalizacion) {
        Catalogo.ProductoDetalle producto = api.producto(productoId);
        if (buscarVariante(producto, varianteId).isEmpty()) {
            throw new ApiException(409, "Esa prenda ya no está disponible", Map.of());
        }
        carrito.agregar(productoId, varianteId, talla, cantidad, personalizacion);
    }

    /** Consulta los precios actuales. Las prendas que se retiraron del catálogo salen del carrito. */
    public List<LineaCarrito> lineas() {
        Map<Long, Optional<Catalogo.ProductoDetalle>> productos = new HashMap<>();
        List<LineaCarrito> lineas = new ArrayList<>();
        for (ItemCarrito item : carrito.getItems()) {
            Optional<LineaCarrito> linea = productos.computeIfAbsent(item.productoId(), this::buscarProducto)
                    .flatMap(p -> buscarVariante(p, item.varianteId()).map(v -> armar(item, p, v)));
            linea.ifPresentOrElse(lineas::add, () -> carrito.quitar(item.numero()));
        }
        return lineas;
    }

    public Ventas.PedidoCreado enviar(Formularios.Compra compra) {
        List<Formularios.Item> items = carrito.getItems().stream()
                .map(i -> new Formularios.Item(i.varianteId(), i.cantidad(), i.talla(), i.personalizacion()))
                .toList();
        Formularios.Cliente cliente = new Formularios.Cliente(compra.nombre(), compra.telefono(), null, null,
                compra.ciudad(), compra.direccion());
        Ventas.PedidoCreado pedido = api.crearPedido(new Formularios.Pedido(cliente, carrito.getCanal(),
                compra.modalidad(), items, null, null, null));
        carrito.terminar(pedido);
        return pedido;
    }

    private Optional<Catalogo.ProductoDetalle> buscarProducto(Long id) {
        try {
            return Optional.of(api.producto(id));
        } catch (ApiException e) {
            if (e.getEstado() == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }

    private static Optional<Catalogo.VarianteTienda> buscarVariante(Catalogo.ProductoDetalle producto, Long id) {
        return producto.colores().stream().flatMap(c -> c.variantes().stream())
                .filter(v -> v.id().equals(id)).findFirst();
    }

    private static LineaCarrito armar(ItemCarrito item, Catalogo.ProductoDetalle p, Catalogo.VarianteTienda v) {
        // En una talla por encargo se cobra el precio pleno del modelo, igual que lo calcula el catálogo
        Catalogo.VarianteTienda precio = item.talla() == null ? v : p.colores().stream()
                .flatMap(c -> c.variantes().stream())
                .filter(o -> o.color().equals(v.color()) && o.tela().equals(v.tela())
                        && o.pieza().equals(v.pieza()) && o.genero().equals(v.genero()))
                .max(Comparator.comparing(Catalogo.VarianteTienda::precio)).orElse(v);
        boolean porEncargo = item.talla() != null || v.stock() < item.cantidad();
        return new LineaCarrito(item.numero(), p.id(), p.nombre(), v.color(),
                item.talla() == null ? v.talla() : item.talla(), detalle(v), imagen(p, v.color()), item.cantidad(),
                porEncargo, item.personalizacion(), precio.precio(), precio.precioFinal());
    }

    private static String detalle(Catalogo.VarianteTienda v) {
        List<String> partes = new ArrayList<>();
        if (v.descripcion() != null && !v.descripcion().equalsIgnoreCase(v.color())) {
            partes.add(v.descripcion());
        }
        if ("BLUSA".equals(v.pieza())) {
            partes.add("solo blusa");
        } else if ("PANTALON".equals(v.pieza())) {
            partes.add("solo pantalón");
        }
        if ("PREMIUM".equals(v.tela())) {
            partes.add("tela premium");
        }
        return String.join(", ", partes);
    }

    private static String imagen(Catalogo.ProductoDetalle p, String color) {
        return p.colores().stream().filter(c -> c.color().equals(color))
                .flatMap(c -> c.imagenes().stream()).findFirst()
                .or(() -> p.imagenesGenerales().stream().findFirst())
                .map(Catalogo.Imagen::archivo).orElse(null);
    }
}
