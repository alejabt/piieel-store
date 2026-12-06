package co.piieel.catalogo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Único lugar donde se calcula el precio con descuento, redondeado a pesos enteros. */
public final class Precios {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private Precios() {
    }

    public static BigDecimal conDescuento(BigDecimal precio, int descuentoPct) {
        if (descuentoPct == 0) {
            return precio;
        }
        BigDecimal descuento = precio.multiply(BigDecimal.valueOf(descuentoPct)).divide(CIEN, 0, RoundingMode.HALF_UP);
        return precio.subtract(descuento);
    }
}
