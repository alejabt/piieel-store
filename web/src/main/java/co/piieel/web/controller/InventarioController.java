package co.piieel.web.controller;

import co.piieel.web.api.ApiException;
import co.piieel.web.api.PanelApi;
import co.piieel.web.api.TiendaApi;
import co.piieel.web.dto.Catalogo;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Controller
@RequestMapping("/admin/inventario")
public class InventarioController {

    /** Una fila de la cuadrícula: un color de un modelo, con sus prendas por talla. */
    public record Fila(String color, String detalle, Map<String, List<Catalogo.Variante>> porTalla) {
    }

    private final PanelApi api;
    private final TiendaApi tienda;

    public InventarioController(PanelApi api, TiendaApi tienda) {
        this.api = api;
        this.tienda = tienda;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) Long producto, Model modelo) {
        List<Catalogo.Producto> productos = api.productos();
        Long elegido = producto != null || productos.isEmpty() ? producto : productos.getFirst().id();
        List<Catalogo.Variante> variantes = elegido == null ? List.of() : api.variantes(elegido);

        modelo.addAttribute("productos", productos);
        modelo.addAttribute("elegido", elegido);
        modelo.addAttribute("tallas", columnas(variantes));
        modelo.addAttribute("filas", filas(variantes));
        modelo.addAttribute("unidades", variantes.stream().mapToInt(Catalogo.Variante::stock).sum());
        return "admin/inventario";
    }

    /** La llama el JavaScript de la cuadrícula; devuelve el stock que quedó. */
    @PostMapping("/{varianteId}/stock")
    public ResponseEntity<Map<String, Object>> ajustar(@PathVariable Long varianteId, @RequestParam int cambio) {
        try {
            Catalogo.Variante v = api.ajustarStock(varianteId, cambio);
            return ResponseEntity.ok(Map.of("stock", v.stock(), "bajo", v.stock() <= v.stockMinimo()));
        } catch (ApiException e) {
            return ResponseEntity.status(e.getEstado()).body(Map.of("mensaje", e.getMessage()));
        }
    }

    /** Las tallas normales de la más pequeña a la más grande y, al final, las combinadas que existan. */
    private List<String> columnas(List<Catalogo.Variante> variantes) {
        List<String> normales = tienda.tallas().stream().map(Catalogo.Talla::nombre).toList();
        TreeSet<String> combinadas = variantes.stream().map(Catalogo.Variante::talla)
                .filter(t -> !normales.contains(t)).collect(Collectors.toCollection(TreeSet::new));
        return Stream.concat(normales.stream(), combinadas.stream()).toList();
    }

    private static List<Fila> filas(List<Catalogo.Variante> variantes) {
        Map<String, List<Catalogo.Variante>> grupos = variantes.stream()
                .sorted(Comparator.comparing(Catalogo.Variante::color))
                .collect(Collectors.groupingBy(v -> v.color() + "|" + detalle(v), LinkedHashMap::new, Collectors.toList()));
        return grupos.values().stream()
                .map(g -> new Fila(g.getFirst().color(), detalle(g.getFirst()),
                        g.stream().collect(Collectors.groupingBy(Catalogo.Variante::talla))))
                .toList();
    }

    private static String detalle(Catalogo.Variante v) {
        StringBuilder texto = new StringBuilder(v.descripcion() == null ? "" : v.descripcion());
        agregar(texto, "PREMIUM".equals(v.tela()), "tela premium");
        agregar(texto, "BLUSA".equals(v.pieza()), "solo blusa");
        agregar(texto, "PANTALON".equals(v.pieza()), "solo pantalón");
        agregar(texto, "HOMBRE".equals(v.genero()), "hombre");
        return texto.toString();
    }

    private static void agregar(StringBuilder texto, boolean aplica, String parte) {
        if (aplica) {
            texto.append(texto.isEmpty() ? "" : " · ").append(parte);
        }
    }
}
