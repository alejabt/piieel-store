package co.piieel.ventas.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formato de dinero que se usa en los mensajes: $180.000. */
public final class Pesos {

    private Pesos() {
    }

    public static String formato(BigDecimal valor) {
        // DecimalFormat no se puede compartir entre hilos, por eso se crea cada vez
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return "$" + new DecimalFormat("#,##0.##", simbolos).format(valor);
    }
}
