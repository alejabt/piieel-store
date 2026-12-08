package co.piieel.catalogo.carga;

import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.entity.Talla;
import co.piieel.catalogo.entity.Variante;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatosInicialesTest {

    private static final Map<String, Talla> TALLAS = Map.of("S", new Talla("S", 3), "M", new Talla("M", 4));

    @Test
    void elLectorRespetaLasComasEntreComillas() {
        List<Map<String, String>> filas = LectorCsv.leer(List.of("estilo,descripcion,nota", "Ímpetu,\"Jogger, cuello V\","));
        assertThat(filas).containsExactly(Map.of("estilo", "Ímpetu", "descripcion", "Jogger, cuello V", "nota", ""));
    }

    @Test
    void unaFilaIncompletaNoSeCarga() {
        assertThatThrownBy(() -> LectorCsv.leer(List.of("a,b", "1"))).hasMessageContaining("2 columnas");
    }

    @Test
    void tallaCombinadaSeparaBlusaYPantalon() {
        Variante v = crear("talla", "S-M");
        assertThat(v.getTallaBlusa().getNombre()).isEqualTo("S");
        assertThat(v.getTallaPantalon().getNombre()).isEqualTo("M");
    }

    @Test
    void soloBlusaNoLlevaTallaDePantalon() {
        assertThat(crear("pieza", "BLUSA").getTallaPantalon()).isNull();
    }

    @Test
    void elDescuentoDelProductoSoloSeAplicaALasPrendasMarcadas() {
        assertThat(crear("con_descuento", "si").precioFinal()).isEqualByComparingTo("179600");
        assertThat(crear("con_descuento", "no").precioFinal()).isEqualByComparingTo("189000");
    }

    @Test
    void elPrecioConDescuentoSeRedondeaALaCentena() {
        assertThat(crear("precio", "189900").precioFinal()).isEqualByComparingTo("180400");
        assertThat(crear("precio", "179900").precioFinal()).isEqualByComparingTo("170900");
    }

    @Test
    void elCostoPuedeQuedarVacio() {
        assertThat(crear("costo", "80000").getCosto()).isEqualByComparingTo("80000");
        assertThat(crear("costo", "").getCosto()).isNull();
    }

    private static Variante crear(String columna, String valor) {
        Map<String, String> fila = new HashMap<>(Map.of("color", "Negro", "descripcion", "", "talla", "S",
                "pieza", "CONJUNTO", "tela", "ESTANDAR", "genero", "MUJER", "unidades", "1", "precio", "189000",
                "con_descuento", "si", "origen", "PROPIO"));
        fila.put("costo", "80000");
        fila.put(columna, valor);
        Producto producto = new Producto();
        producto.setDescuentoPct(5);
        return CargaInicial.crearVariante(fila, producto, TALLAS);
    }
}
