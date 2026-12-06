package co.piieel.catalogo.carga;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Traduce el CSV del inventario que lleva la dueña a filas del sistema.
 * Columnas: seccion,estilo,descripcion,talla,pieza,unidades,precio_unitario,origen,nota
 */
public final class LectorInventario {

    public static final String ESENCIAL = "Esencial";
    public static final String PREMIUM = "Premium";
    public static final String LUZ_DE_VIDA = "Luz de Vida";

    private static final Set<String> ESTILOS_PREMIUM = Set.of("Nova", "Signature");

    /** Los nombres compuestos van antes que los simples para que "Azul cielo oscuro" no quede como "Azul cielo". */
    private static final List<String> COLORES = List.of(
            "Azul cielo oscuro", "Azul cielo", "Azul claro", "Azul rey", "Verde petróleo", "Verde oliva", "Verde",
            "Palo de rosa", "Rosado", "Fucsia", "Magenta", "Salmón", "Mandarino", "Rojo", "Lila", "Índigo",
            "Café", "Abano", "Gris", "Negro");

    private static final String COLOR_DESCONOCIDO = "Por confirmar";

    private LectorInventario() {
    }

    /** @param lineas contenido del archivo, con el encabezado en la primera línea */
    public static List<FilaInventario> leer(List<String> lineas) {
        return lineas.stream().skip(1).filter(linea -> !linea.isBlank())
                .map(LectorInventario::separar).map(LectorInventario::traducir).toList();
    }

    private static FilaInventario traducir(List<String> c) {
        String seccion = c.get(0);
        String estilo = c.get(1);
        String descripcion = c.get(2);
        boolean blanco = seccion.equals("Blancos");

        Pieza pieza = c.get(4).equals("Solo blusa") ? Pieza.BLUSA : Pieza.CONJUNTO;
        String[] tallas = c.get(3).split("-"); // "S-M" = blusa S, pantalón M
        String tallaPantalon = pieza == Pieza.BLUSA ? null : tallas[tallas.length - 1];

        String linea = blanco ? LUZ_DE_VIDA : ESTILOS_PREMIUM.contains(estilo) ? PREMIUM : ESENCIAL;
        return new FilaInventario(estilo, linea, blanco ? "Blanco" : extraerColor(descripcion), descripcion,
                tallas[0], tallaPantalon, pieza,
                seccion.equals("Tela premium") ? Tela.PREMIUM : Tela.ESTANDAR,
                seccion.equals("Hombres") ? Genero.HOMBRE : Genero.MUJER,
                new BigDecimal(c.get(6)),
                c.get(7).equals("Medellín") ? Origen.REVENTA : Origen.PROPIO,
                Integer.parseInt(c.get(5)));
    }

    /**
     * Saca el color de una descripción libre, para poder agrupar fotos y variantes:
     * "Jogger verde oliva" es Verde oliva y "Mandarino con cierre corto con gris" es Mandarino con gris.
     */
    static String extraerColor(String descripcion) {
        String texto = descripcion.toLowerCase();
        String principal = COLORES.stream()
                .filter(color -> texto.contains(color.toLowerCase()))
                // gana el que aparece primero; si empatan, el más largo, que va antes en la lista
                .min((a, b) -> Integer.compare(texto.indexOf(a.toLowerCase()), texto.indexOf(b.toLowerCase())))
                .orElse(COLOR_DESCONOCIDO);
        return COLORES.stream()
                .filter(color -> !color.equals(principal) && texto.contains("con " + color.toLowerCase()))
                .findFirst()
                .map(color -> principal + " con " + color.toLowerCase())
                .orElse(principal);
    }

    /** Separa por comas respetando los textos entre comillas. */
    static List<String> separar(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;
        for (char c : linea.toCharArray()) {
            if (c == '"') {
                entreComillas = !entreComillas;
            } else if (c == ',' && !entreComillas) {
                campos.add(campo.toString().trim());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }
        campos.add(campo.toString().trim());
        return campos;
    }
}
