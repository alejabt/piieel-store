package co.piieel.ventas.catalogo;

import java.math.BigDecimal;

/** Datos de una variante tal como los entrega catalogo-service (solo los que ventas necesita). */
public record VarianteCatalogo(
        Long id,
        String productoNombre,
        boolean productoActivo,
        String talla,
        String color,
        String descripcion,
        String pieza,
        String tela,
        String genero,
        BigDecimal precio,
        BigDecimal precioFinal,
        BigDecimal costo,
        int stock,
        int stockMinimo) {
}
