package co.piieel.ventas.dto;

import co.piieel.ventas.entity.DetallePedido;

import java.math.BigDecimal;

public record DetallePedidoResponse(Long id, Long varianteId, String productoNombre, String talla, String color,
                                    String descripcion, int cantidad, BigDecimal precioUnitario,
                                    BigDecimal costoUnitario, String personalizacion, boolean porEncargo) {

    public static DetallePedidoResponse de(DetallePedido d) {
        return new DetallePedidoResponse(d.getId(), d.getVarianteId(), d.getProductoNombre(), d.getTalla(),
                d.getColor(), d.getDescripcion(), d.getCantidad(), d.getPrecioUnitario(), d.getCostoUnitario(),
                d.getPersonalizacion(), d.isPorEncargo());
    }
}
