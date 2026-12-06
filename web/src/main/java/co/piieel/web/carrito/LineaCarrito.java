package co.piieel.web.carrito;

import java.math.BigDecimal;

/** Un renglón del carrito con los datos y el precio actuales del catálogo. */
public record LineaCarrito(int numero, Long productoId, String nombre, String color, String talla, String detalle,
                           String imagen, int cantidad, boolean porEncargo, String personalizacion, BigDecimal precio,
                           BigDecimal precioFinal) {

    public BigDecimal getTotal() {
        return precioFinal.multiply(BigDecimal.valueOf(cantidad));
    }

    public BigDecimal getTotalSinDescuento() {
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }
}
