package co.piieel.web.controller;

import co.piieel.web.api.PanelApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioAdminController {

    private final PanelApi api;

    public InicioAdminController(PanelApi api) {
        this.api = api;
    }

    @GetMapping("/admin")
    public String inicio(Model modelo) {
        modelo.addAttribute("panel", api.panel());
        return "admin/inicio";
    }
}
