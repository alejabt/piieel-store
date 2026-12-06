package co.piieel.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;

/** Ficha completa del producto: variantes y fotos agrupadas por color. */
public record ProductoDetalleResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precioDesde,
        int descuentoPct,
        BigDecimal precioDesdeFinal,
        boolean activo,
        LineaResponse linea,
        List<ColorResponse> colores,
        List<ImagenResponse> imagenesGenerales) {
}
