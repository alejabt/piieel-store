package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;
import co.piieel.catalogo.entity.Variante;
import co.piieel.catalogo.service.Precios;

import java.math.BigDecimal;

/** Variante completa, con datos internos (costo, origen). Solo para el panel y para ventas-service. */
public record VarianteResponse(
        Long id,
        Long productoId,
        String productoNombre,
        boolean productoActivo,
        TallaResponse tallaBlusa,
        TallaResponse tallaPantalon,
        String talla,
        String color,
        String descripcion,
        Pieza pieza,
        Tela tela,
        Genero genero,
        BigDecimal precio,
        int descuentoPct,
        BigDecimal precioFinal,
        BigDecimal costo,
        Origen origen,
        int stock,
        int stockMinimo) {

    public static VarianteResponse de(Variante v) {
        int descuento = v.getProducto().getDescuentoPct();
        return new VarianteResponse(v.getId(), v.getProducto().getId(), v.getProducto().getNombre(),
                v.getProducto().isActivo(), TallaResponse.de(v.getTallaBlusa()), TallaResponse.de(v.getTallaPantalon()),
                v.tallaTexto(), v.getColor(), v.getDescripcion(), v.getPieza(), v.getTela(), v.getGenero(),
                v.getPrecio(), descuento, Precios.conDescuento(v.getPrecio(), descuento), v.getCosto(),
                v.getOrigen(), v.getStock(), v.getStockMinimo());
    }

    /** La misma prenda mandada a hacer en otra talla: no tiene stock y su costo aún no se conoce. */
    public VarianteResponse porEncargo(String nuevaTalla, BigDecimal nuevoPrecio) {
        return new VarianteResponse(id, productoId, productoNombre, productoActivo, null, null, nuevaTalla, color,
                descripcion, pieza, tela, genero, nuevoPrecio, descuentoPct,
                Precios.conDescuento(nuevoPrecio, descuentoPct), null, origen, 0, stockMinimo);
    }
}
