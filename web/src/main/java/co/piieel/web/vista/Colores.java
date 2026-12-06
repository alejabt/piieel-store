package co.piieel.web.vista;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

/**
 * Tono de cada color, tomado de las fotos del catálogo. Se usa para las muestras y para dibujar el uniforme
 * cuando un color no tiene fotos.
 */
@Component("colores")
public class Colores {

    private static final String NEUTRO = "#CFC7B8";

    private static final Map<String, String> TONOS = Map.ofEntries(
            Map.entry("blanco", "#FDFDFB"), Map.entry("negro", "#1B1B1D"), Map.entry("gris", "#A9AEB3"),
            Map.entry("salmón", "#F62C69"), Map.entry("mandarino", "#FC7F72"), Map.entry("rojo", "#CB0A22"),
            Map.entry("fucsia", "#F31C8B"), Map.entry("magenta", "#A51793"), Map.entry("rosado", "#F2AECA"),
            Map.entry("palo de rosa", "#E0A09E"), Map.entry("lila", "#7D91E2"), Map.entry("índigo", "#4655A0"),
            Map.entry("azul", "#20B5E8"), Map.entry("azul rey", "#192EC9"), Map.entry("azul cielo", "#6AA6F2"),
            Map.entry("azul cielo oscuro", "#2F6DB2"), Map.entry("azul claro", "#ABD4ED"), Map.entry("aguamarina", "#43D6E8"),
            Map.entry("verde oliva", "#8FA187"), Map.entry("verde petróleo", "#235470"), Map.entry("verde sena", "#2A7784"),
            Map.entry("café", "#4D2C2B"), Map.entry("abano", "#D0AC92"));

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
