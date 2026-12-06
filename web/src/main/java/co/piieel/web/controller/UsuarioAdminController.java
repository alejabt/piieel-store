package co.piieel.web.controller;

import co.piieel.web.api.PanelApi;
import co.piieel.web.dto.Formularios;
import co.piieel.web.dto.Usuarios;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioAdminController {

    private final PanelApi api;

    public UsuarioAdminController(PanelApi api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("usuarios", api.usuarios());
        return "admin/usuarios";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model modelo) {
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Usuario(null, null, null, "VENDEDOR", true));
        }
        return "admin/usuario";
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable Long id, Model modelo) {
        Usuarios.Usuario u = api.usuario(id);
        modelo.addAttribute("usuario", u);
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Usuario(u.nombre(), u.email(), null, u.rol(), u.activo()));
        }
        return "admin/usuario";
    }

    @PostMapping
    public String crear(Formularios.Usuario form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Usuario creado", () -> api.crearUsuario(completar(form)))) {
            avisos.addFlashAttribute("form", sinPassword(form));
            return "redirect:/admin/usuarios/nuevo";
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, Formularios.Usuario form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Cambios guardados", () -> api.actualizarUsuario(id, completar(form)))) {
            avisos.addFlashAttribute("form", sinPassword(form));
            return "redirect:/admin/usuarios/" + id;
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Usuario eliminado", () -> api.eliminarUsuario(id));
        return "redirect:/admin/usuarios";
    }

    private static Formularios.Usuario completar(Formularios.Usuario f) {
        return new Formularios.Usuario(f.nombre(), f.email(), f.password(), f.rol(), Boolean.TRUE.equals(f.activo()));
    }

    private static Formularios.Usuario sinPassword(Formularios.Usuario f) {
        return new Formularios.Usuario(f.nombre(), f.email(), null, f.rol(), Boolean.TRUE.equals(f.activo()));
    }
}
