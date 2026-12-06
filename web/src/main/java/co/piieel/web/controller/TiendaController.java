package co.piieel.web.controller;

import co.piieel.web.api.TiendaApi;
import co.piieel.web.carrito.Carrito;
import co.piieel.web.config.PropiedadesTienda;
import co.piieel.web.dto.Catalogo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class TiendaController {

    private static final Set<String> CANALES_REDES = Set.of("TIKTOK", "INSTAGRAM");

    private final TiendaApi api;
    private final Carrito carrito;
    private final PropiedadesTienda propiedades;

    public TiendaController(TiendaApi api, Carrito carrito, PropiedadesTienda propiedades) {
        this.api = api;
        this.carrito = carrito;
        this.propiedades = propiedades;
    }

    @GetMapping("/")
    public String inicio(Model modelo) {
        Map<Long, List<Catalogo.Producto>> porLinea = api.productos(null, null, false, null).stream()
                .collect(Collectors.groupingBy(p -> p.linea().id()));
        modelo.addAttribute("lineas", api.lineas());
        modelo.addAttribute("porLinea", porLinea);
        return "tienda/inicio";
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) String linea, @RequestParam(required = false) String talla,
                           @RequestParam(defaultValue = "false") boolean descuento,
                           @RequestParam(required = false) String orden, Model modelo) {
        modelo.addAttribute("lineas", api.lineas());
        modelo.addAttribute("tallas", api.tallas());
        modelo.addAttribute("productos", api.productos(linea, talla, descuento, orden));
        modelo.addAttribute("linea", linea);
        modelo.addAttribute("talla", talla);
        modelo.addAttribute("descuento", descuento);
        modelo.addAttribute("orden", orden);
        return "tienda/catalogo";
    }

    @GetMapping("/producto/{id}")
    public String producto(@PathVariable Long id, @RequestParam(required = false) String canal, Model modelo) {
        if (canal != null && CANALES_REDES.contains(canal)) {
            carrito.setCanal(canal);
        }
        modelo.addAttribute("producto", api.producto(id));
        modelo.addAttribute("tallas", api.tallas().stream().map(Catalogo.Talla::nombre).toList());
        return "tienda/producto";
    }

    @GetMapping("/tallas")
    public String tallas(Model modelo) {
        modelo.addAttribute("medidas", propiedades.guiaTallas());
        return "tienda/tallas";
    }
}
