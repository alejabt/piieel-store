package co.piieel.web.vista;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

/**
 * Tono aproximado de cada color del inventario. Se usa para las muestras y para dibujar el uniforme
 * mientras el producto no tenga fotos.
 */
@Component("colores")
public class Colores {

    private static final String NEUTRO = "#CFC7B8";

    private static final Map<String, String> TONOS = Map.ofEntries(
            Map.entry("blanco", "#FDFDFB"), Map.entry("negro", "#25282B"), Map.entry("gris", "#8F959A"),
            Map.entry("salmón", "#F1957E"), Map.entry("mandarino", "#EE7F3B"), Map.entry("rojo", "#BF2A33"),
            Map.entry("fucsia", "#C21F7C"), Map.entry("magenta", "#A92569"), Map.entry("rosado", "#EFA8BF"),
            Map.entry("palo de rosa", "#D8A7A5"), Map.entry("lila", "#B59BD3"), Map.entry("índigo", "#353F78"),
            Map.entry("azul rey", "#2647A6"), Map.entry("azul cielo", "#8FC4E6"),
            Map.entry("azul cielo oscuro", "#5A98C4"), Map.entry("azul claro", "#ABD4ED"),
            Map.entry("verde", "#42905D"), Map.entry("verde oliva", "#6C7443"), Map.entry("verde petróleo", "#17595F"),
            Map.entry("café", "#6C4B38"), Map.entry("abano", "#C39B6E"));

    public String principal(String color) {
        return tono(partes(color)[0]);
    }

    /** En "Fucsia con negro", el negro. Si es de un solo color, el mismo principal. */
    public String secundario(String color) {
        String[] partes = partes(color);
        return tono(partes[partes.length - 1]);
    }

    /** Variables CSS que usan la muestra y el dibujo del uniforme. */
    public String estilo(String color) {
        return "--c1:" + principal(color) + ";--c2:" + secundario(color);
    }

    private static String[] partes(String color) {
        return color == null ? new String[]{""} : color.toLowerCase(Locale.ROOT).split(" con ", 2);
    }

    private static String tono(String nombre) {
        return TONOS.getOrDefault(nombre.trim(), NEUTRO);
    }
}
