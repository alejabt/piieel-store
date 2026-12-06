package co.piieel.ventas.service;

import co.piieel.ventas.entity.Pedido;

/** Mueve en el catálogo el stock de las prendas de un pedido. Las prendas por encargo no cuentan. */
public interface InventarioService {

    /** Si después de reservar falla algo en ventas, devuelve el stock automáticamente. */
    void reservar(Pedido pedido);

    void liberar(Pedido pedido);
}
