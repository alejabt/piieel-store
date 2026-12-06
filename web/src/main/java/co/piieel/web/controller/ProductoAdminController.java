package co.piieel.web.controller;

import co.piieel.web.api.PanelApi;
import co.piieel.web.api.TiendaApi;
import co.piieel.web.dto.Catalogo;
import co.piieel.web.dto.Formularios;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/productos")
public class ProductoAdminController {

    private final PanelApi api;
    private final TiendaApi tienda;

    public ProductoAdminController(PanelApi api, TiendaApi tienda) {
        this.api = api;
        this.tienda = tienda;
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("productos", api.productos());
        return "admin/productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model modelo) {
        modelo.addAttribute("lineas", tienda.lineas());
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Producto(null, null, null, 0, true, null));
        }
        return "admin/producto";
    }

    @PostMapping
    public String crear(Formularios.Producto form, RedirectAttributes avisos) {
        List<Long> id = new ArrayList<>();
        boolean creado = Acciones.ejecutar(avisos, "Producto creado. Ahora agrega sus prendas y fotos",
                () -> id.add(api.crearProducto(completar(form)).id()));
        if (!creado) {
            avisos.addFlashAttribute("form", form);
            return "redirect:/admin/productos/nuevo";
        }
        return "redirect:/admin/productos/" + id.getFirst();
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable Long id, Model modelo) {
        Catalogo.ProductoDetalle producto = api.producto(id);
        List<Catalogo.Imagen> fotos = new ArrayList<>(producto.imagenesGenerales());
        producto.colores().forEach(c -> fotos.addAll(c.imagenes()));

        modelo.addAttribute("producto", producto);
        modelo.addAttribute("fotos", fotos);
        modelo.addAttribute("prendas", api.variantes(id));
        modelo.addAttribute("lineas", tienda.lineas());
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Producto(producto.nombre(), producto.descripcion(),
                    producto.precioDesde(), producto.descuentoPct(), producto.activo(), producto.linea().id()));
        }
        return "admin/producto";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, Formularios.Producto form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Cambios guardados", () -> api.actualizarProducto(id, completar(form)))) {
            avisos.addFlashAttribute("form", form);
        }
        return "redirect:/admin/productos/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "El producto ya no aparece en la tienda", () -> api.eliminarProducto(id));
        return "redirect:/admin/productos";
    }

    // ---------- fotos ----------

    @PostMapping("/{id}/fotos")
    public String subirFotos(@PathVariable Long id, @RequestParam List<MultipartFile> archivos,
                             @RequestParam(required = false) String color, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Fotos guardadas", () -> archivos.forEach(a -> api.subirFoto(id, a, color)));
        return "redirect:/admin/productos/" + id + "#fotos";
    }

    @PostMapping("/{id}/fotos/{fotoId}/eliminar")
    public String eliminarFoto(@PathVariable Long id, @PathVariable Long fotoId, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Foto eliminada", () -> api.eliminarFoto(id, fotoId));
        return "redirect:/admin/productos/" + id + "#fotos";
    }

    // ---------- prendas (variantes) ----------

    @GetMapping("/{id}/prendas/nueva")
    public String nuevaPrenda(@PathVariable Long id, Model modelo) {
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Variante(id, null, null, null, null, "CONJUNTO", "ESTANDAR",
                    "MUJER", null, true, null, "PROPIO", 1, 1));
        }
        return formularioPrenda(id, modelo);
    }

    @GetMapping("/{id}/prendas/{prendaId}")
    public String editarPrenda(@PathVariable Long id, @PathVariable Long prendaId, Model modelo) {
        Catalogo.Variante v = api.variante(prendaId);
        modelo.addAttribute("prendaId", prendaId);
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Variante(id,
                    v.tallaBlusa() == null ? null : v.tallaBlusa().id(),
                    v.tallaPantalon() == null ? null : v.tallaPantalon().id(),
                    v.color(), v.descripcion(), v.pieza(), v.tela(), v.genero(), v.precio(),
                    v.aplicaDescuento(), v.costo(), v.origen(), v.stock(), v.stockMinimo()));
        }
        return formularioPrenda(id, modelo);
    }

    private String formularioPrenda(Long id, Model modelo) {
        modelo.addAttribute("producto", api.producto(id));
        modelo.addAttribute("tallas", tienda.tallas());
        return "admin/prenda";
    }

    @PostMapping("/{productoId}/prendas")
    public String crearPrenda(@PathVariable Long productoId, Formularios.Variante form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Prenda agregada", () -> api.crearVariante(completar(form)))) {
            avisos.addFlashAttribute("form", form);
            return "redirect:/admin/productos/" + productoId + "/prendas/nueva";
        }
        return "redirect:/admin/productos/" + productoId + "#prendas";
    }

    @PostMapping("/{productoId}/prendas/{prendaId}")
    public String actualizarPrenda(@PathVariable Long productoId, @PathVariable Long prendaId,
                                   Formularios.Variante form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Prenda actualizada", () -> api.actualizarVariante(prendaId, completar(form)))) {
            avisos.addFlashAttribute("form", form);
            return "redirect:/admin/productos/" + productoId + "/prendas/" + prendaId;
        }
        return "redirect:/admin/productos/" + productoId + "#prendas";
    }

    @PostMapping("/{productoId}/prendas/{prendaId}/eliminar")
    public String eliminarPrenda(@PathVariable Long productoId, @PathVariable Long prendaId, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Prenda eliminada", () -> api.eliminarVariante(prendaId));
        return "redirect:/admin/productos/" + productoId + "#prendas";
    }

    /** Una casilla sin marcar no se envía: aquí se convierte en "no". */
    private static Formularios.Producto completar(Formularios.Producto f) {
        return new Formularios.Producto(f.nombre(), f.descripcion(), f.precioDesde(), f.descuentoPct(),
                Boolean.TRUE.equals(f.activo()), f.lineaId());
    }

    private static Formularios.Variante completar(Formularios.Variante f) {
        return new Formularios.Variante(f.productoId(), f.tallaBlusaId(), f.tallaPantalonId(), f.color(),
                f.descripcion(), f.pieza(), f.tela(), f.genero(), f.precio(), Boolean.TRUE.equals(f.aplicaDescuento()),
                f.costo(), f.origen(), f.stock(), f.stockMinimo());
    }
}
