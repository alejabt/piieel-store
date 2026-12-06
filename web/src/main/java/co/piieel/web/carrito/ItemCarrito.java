package co.piieel.web.carrito;

import java.io.Serializable;

/**
 * Lo que la clienta eligió. No guarda el precio: se consulta cada vez que se muestra el carrito.
 *
 * @param talla solo si pidió una talla que no está en inventario
 */
public record ItemCarrito(int numero, Long productoId, Long varianteId, String talla, int cantidad,
                          String personalizacion) implements Serializable {

    ItemCarrito conCantidad(int nueva) {
        return new ItemCarrito(numero, productoId, varianteId, talla, nueva, personalizacion);
    }
}
