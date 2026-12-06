package co.piieel.web.vista;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/** Da formato a los datos en las plantillas: ${@formato.pesos(total)}. */
@Component("formato")
public class Formato {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", ESPANOL);
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("d MMM yyyy", ESPANOL);
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", ESPANOL);

    private static final Map<String, String> NOMBRES = Map.ofEntries(
            Map.entry("PENDIENTE", "Pendiente"), Map.entry("SEPARADO", "Separado"), Map.entry("PAGADO", "Pagado"),
            Map.entry("ENVIADO", "Enviado"), Map.entry("ENTREGADO", "Entregado"), Map.entry("CANCELADO", "Cancelado"),
            Map.entry("STOCK", "En stock"), Map.entry("ENCARGO", "Por encargo"),
            Map.entry("WEB", "Página web"), Map.entry("WHATSAPP", "WhatsApp"), Map.entry("PRESENCIAL", "Presencial"),
            Map.entry("TIKTOK", "TikTok"), Map.entry("INSTAGRAM", "Instagram"),
            Map.entry("BANCOLOMBIA", "Bancolombia"), Map.entry("EFECTIVO", "Efectivo"),
            Map.entry("SALDO_FAVOR", "Saldo a favor"),
            Map.entry("SEPARAR", "Separar con la mitad"), Map.entry("COMPLETO", "Pagar completo"),
            Map.entry("CONJUNTO", "Conjunto"), Map.entry("BLUSA", "Solo blusa"), Map.entry("PANTALON", "Solo pantalón"),
            Map.entry("ESTANDAR", "Estándar"), Map.entry("PREMIUM", "Premium"),
            Map.entry("MUJER", "Mujer"), Map.entry("HOMBRE", "Hombre"),
            Map.entry("PROPIO", "Propio"), Map.entry("REVENTA", "Reventa"),
            Map.entry("PERSONA", "Persona"), Map.entry("EMPRESA", "Empresa"),
            Map.entry("BASE", "Base"), Map.entry("INGRESO", "Ingreso"), Map.entry("EGRESO", "Gasto"),
            Map.entry("VENTA", "Venta"), Map.entry("TELA", "Tela"), Map.entry("CONFECCION", "Confección"),
            Map.entry("BORDADO", "Bordado"), Map.entry("ENVIO", "Envío"),
            Map.entry("DESPLAZAMIENTO", "Desplazamiento"), Map.entry("OTRO", "Otro"),
            Map.entry("FICHA", "Página del producto"),
            Map.entry("ADMIN", "Administradora"), Map.entry("VENDEDOR", "Vendedora"));

    /** 180000 → $180.000 */
    public String pesos(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return new DecimalFormat("$#,##0.##;-$#,##0.##", simbolos).format(valor);
    }

    /** Para los campos de formulario: 180000.00 → 180000 */
    public String numero(BigDecimal valor) {
        return valor == null ? "" : valor.stripTrailingZeros().toPlainString();
    }

    public String fecha(LocalDateTime fecha) {
        return fecha == null ? "" : FECHA_HORA.format(fecha);
    }

    public String dia(LocalDate dia) {
        return dia == null ? "" : DIA.format(dia);
    }

    /** "2026-12" → diciembre 2026 */
    public String mes(String mes) {
        return MES.format(YearMonth.parse(mes));
    }

    /** Nombre para mostrar de un valor interno: SALDO_FAVOR → Saldo a favor */
    public String nombre(String valor) {
        return valor == null ? "" : NOMBRES.getOrDefault(valor, valor);
    }

    /** Enlace para escribirle a una clienta; agrega el 57 a los celulares colombianos. */
    public String whatsapp(String telefono) {
        return "https://wa.me/" + (telefono.length() == 10 ? "57" + telefono : telefono);
    }

    /** "573028219417" como "302 821 9417". */
    public String celular(String telefono) {
        return telefono.replaceFirst("^57(\\d{3})(\\d{3})(\\d{4})$", "$1 $2 $3");
    }
}
