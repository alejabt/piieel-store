package co.piieel.catalogo.carga;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lee un CSV con encabezado. Cada fila queda como un mapa de columna a valor. */
final class LectorCsv {

    private LectorCsv() {
    }

    static List<Map<String, String>> leer(Path archivo) throws IOException {
        return leer(Files.readAllLines(archivo));
    }

    static List<Map<String, String>> leer(List<String> lineas) {
        List<String> columnas = separar(lineas.getFirst());
        return lineas.stream().skip(1).filter(linea -> !linea.isBlank()).map(linea -> {
            List<String> valores = separar(linea);
            if (valores.size() != columnas.size()) {
                throw new IllegalArgumentException("Se esperaban " + columnas.size() + " columnas en: " + linea);
            }
            Map<String, String> fila = new HashMap<>();
            for (int i = 0; i < columnas.size(); i++) {
                fila.put(columnas.get(i), valores.get(i));
            }
            return fila;
        }).toList();
    }

    /** Separa por comas respetando los textos entre comillas. */
    private static List<String> separar(String linea) {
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
