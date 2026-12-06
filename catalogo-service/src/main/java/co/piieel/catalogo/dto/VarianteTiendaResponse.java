package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;
import co.piieel.catalogo.entity.Variante;
import co.piieel.catalogo.service.Precios;

import java.math.BigDecimal;

/** Variante como la ve la clienta: sin costo, origen ni stock mínimo, que son datos internos. */
public record VarianteTiendaResponse(
        Long id,
        String talla,
        String color,
        String descripcion,
        Pieza pieza,
        Tela tela,
        Genero genero,
        BigDecimal precio,
        BigDecimal precioFinal,
        int stock) {

    public static VarianteTiendaResponse de(Variante v) {
        return new VarianteTiendaResponse(v.getId(), v.tallaTexto(), v.getColor(), v.getDescripcion(),
                v.getPieza(), v.getTela(), v.getGenero(), v.getPrecio(),
                Precios.conDescuento(v.getPrecio(), v.getProducto().getDescuentoPct()), v.getStock());
    }
}
