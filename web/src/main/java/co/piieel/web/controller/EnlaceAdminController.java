package co.piieel.web.controller;

import co.piieel.web.api.PanelApi;
import co.piieel.web.dto.Catalogo;
import co.piieel.web.dto.Formularios;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/enlaces")
public class EnlaceAdminController {

    private final PanelApi api;

    public EnlaceAdminController(PanelApi api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("enlaces", api.enlaces());
        modelo.addAttribute("productos", api.productos().stream().filter(Catalogo.Producto::activo).toList());
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Enlace(null, null, "TIKTOK", "FICHA", true));
        }
        return "admin/enlaces";
    }

    @PostMapping
    public String crear(Formularios.Enlace form, RedirectAttributes avisos) {
        Formularios.Enlace nuevo = new Formularios.Enlace(form.codigo(), form.productoId(), form.plataforma(),
                form.destino(), true);
        if (!Acciones.ejecutar(avisos, "Enlace creado. Cópialo y pégalo en tu publicación", () -> api.crearEnlace(nuevo))) {
            avisos.addFlashAttribute("form", form);
        }
        return "redirect:/admin/enlaces";
    }

    /** Activa el enlace si estaba pausado y al revés. */
    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Enlace actualizado", () -> {
            Catalogo.Enlace e = api.enlace(id);
            api.actualizarEnlace(id, new Formularios.Enlace(e.codigo(), e.productoId(), e.plataforma(), e.destino(),
                    !e.activo()));
        });
        return "redirect:/admin/enlaces";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Enlace eliminado", () -> api.eliminarEnlace(id));
        return "redirect:/admin/enlaces";
    }
}
