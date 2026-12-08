package co.piieel.catalogo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Único lugar donde se calcula el precio con descuento, redondeado a la centena más cercana. */
public final class Precios {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private Precios() {
    }

    public static BigDecimal conDescuento(BigDecimal precio, int descuentoPct) {
        if (descuentoPct == 0) {
            return precio;
        }
        BigDecimal rebajado = precio.multiply(BigDecimal.valueOf(100 - descuentoPct)).divide(CIEN);
        return rebajado.divide(CIEN, 0, RoundingMode.HALF_UP).multiply(CIEN);
    }
}
