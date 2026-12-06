package co.piieel.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;

/** Resumen de un producto para el listado del catálogo. */
public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precioDesde,
        int descuentoPct,
        BigDecimal precioDesdeFinal,
        boolean activo,
        LineaResponse linea,
        String imagen,
        List<String> colores,
        List<String> tallas,
        int stockTotal) {
}
