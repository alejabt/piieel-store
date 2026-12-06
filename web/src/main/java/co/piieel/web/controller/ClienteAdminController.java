package co.piieel.web.controller;

import co.piieel.web.api.PanelApi;
import co.piieel.web.dto.Formularios;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/clientes")
public class ClienteAdminController {

    private final PanelApi api;

    public ClienteAdminController(PanelApi api) {
        this.api = api;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String buscar, Model modelo) {
        modelo.addAttribute("clientes", api.clientes(buscar));
        modelo.addAttribute("buscar", buscar);
        return "admin/clientes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model modelo) {
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Cliente(null, null, "PERSONA", null, null, null));
        }
        return "admin/cliente";
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("cliente", api.cliente(id));
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", modelo.getAttribute("cliente"));
        }
        return "admin/cliente";
    }

    @PostMapping
    public String crear(Formularios.Cliente form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Cliente registrado", () -> api.crearCliente(form))) {
            avisos.addFlashAttribute("form", form);
            return "redirect:/admin/clientes/nuevo";
        }
        return "redirect:/admin/clientes";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, Formularios.Cliente form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Cambios guardados", () -> api.actualizarCliente(id, form))) {
            avisos.addFlashAttribute("form", form);
            return "redirect:/admin/clientes/" + id;
        }
        return "redirect:/admin/clientes";
    }
}
