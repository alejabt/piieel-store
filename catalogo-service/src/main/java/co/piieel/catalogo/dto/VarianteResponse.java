package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;
import co.piieel.catalogo.entity.Variante;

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
        boolean aplicaDescuento,
        int descuentoPct,
        BigDecimal precioFinal,
        BigDecimal costo,
        Origen origen,
        int stock,
        int stockMinimo) {

    public static VarianteResponse de(Variante v) {
        return new VarianteResponse(v.getId(), v.getProducto().getId(), v.getProducto().getNombre(),
                v.getProducto().isActivo(), TallaResponse.de(v.getTallaBlusa()), TallaResponse.de(v.getTallaPantalon()),
                v.tallaTexto(), v.getColor(), v.getDescripcion(), v.getPieza(), v.getTela(), v.getGenero(),
                v.getPrecio(), v.isAplicaDescuento(), v.descuentoPct(), v.precioFinal(), v.getCosto(),
                v.getOrigen(), v.getStock(), v.getStockMinimo());
    }

    /** La misma prenda mandada a hacer en otra talla, al precio de otra. No tiene stock y su costo aún no se conoce. */
    public VarianteResponse porEncargo(String nuevaTalla, Variante referencia) {
        return new VarianteResponse(id, productoId, productoNombre, productoActivo, null, null, nuevaTalla, color,
                descripcion, pieza, tela, genero, referencia.getPrecio(), referencia.isAplicaDescuento(),
                referencia.descuentoPct(), referencia.precioFinal(), null, origen, 0, stockMinimo);
    }
}
