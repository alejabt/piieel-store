package co.piieel.web.carrito;

import co.piieel.web.dto.Ventas;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Carrito de una visita a la tienda: vive en la sesión del servidor. */
@Component
@SessionScope
public class Carrito implements Serializable {

    public static final int MAX_CANTIDAD = 50;
    private static final int MAX_ITEMS = 30;

    private final List<ItemCarrito> items = new ArrayList<>();
    private int siguienteNumero = 1;
    private String canal = "WEB";
    private Ventas.PedidoCreado ultimoPedido;

    /** Si la misma prenda ya estaba, suma las cantidades. */
    public synchronized void agregar(Long productoId, Long varianteId, String talla, int cantidad,
                                     String personalizacion) {
        for (int i = 0; i < items.size(); i++) {
            ItemCarrito item = items.get(i);
            if (item.varianteId().equals(varianteId) && Objects.equals(item.talla(), talla)
                    && Objects.equals(item.personalizacion(), personalizacion)) {
                items.set(i, item.conCantidad(limitar(item.cantidad() + cantidad)));
                return;
            }
        }
        if (items.size() < MAX_ITEMS) {
            items.add(new ItemCarrito(siguienteNumero++, productoId, varianteId, talla, limitar(cantidad), personalizacion));
        }
    }

    public synchronized void cambiarCantidad(int numero, int cantidad) {
        items.replaceAll(item -> item.numero() == numero ? item.conCantidad(limitar(cantidad)) : item);
    }

    public synchronized void quitar(int numero) {
        items.removeIf(item -> item.numero() == numero);
    }

    public synchronized List<ItemCarrito> getItems() {
        return List.copyOf(items);
    }

    public synchronized int getUnidades() {
        return items.stream().mapToInt(ItemCarrito::cantidad).sum();
    }

    public synchronized void terminar(Ventas.PedidoCreado pedido) {
        items.clear();
        ultimoPedido = pedido;
    }

    public Ventas.PedidoCreado getUltimoPedido() {
        return ultimoPedido;
    }

    public String getCanal() {
        return canal;
    }

    /** Recuerda si la clienta llegó por un enlace de TikTok o Instagram, para saber de dónde vino el pedido. */
    public void setCanal(String canal) {
        this.canal = canal;
    }

    private static int limitar(int cantidad) {
        return Math.clamp(cantidad, 1, MAX_CANTIDAD);
    }
}
