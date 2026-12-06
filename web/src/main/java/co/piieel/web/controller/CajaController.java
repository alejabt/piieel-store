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

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequestMapping("/admin/caja")
public class CajaController {

    private static final List<String> CATEGORIAS_GASTO =
            List.of("TELA", "CONFECCION", "BORDADO", "ENVIO", "DESPLAZAMIENTO", "OTRO");

    private final PanelApi api;

    public CajaController(PanelApi api) {
        this.api = api;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) String mes, Model modelo) {
        YearMonth consultado = leerMes(mes);
        modelo.addAttribute("mes", consultado.toString());
        modelo.addAttribute("anterior", consultado.minusMonths(1).toString());
        modelo.addAttribute("siguiente", consultado.isBefore(YearMonth.now()) ? consultado.plusMonths(1).toString() : null);
        modelo.addAttribute("hoy", LocalDate.now().toString());
        modelo.addAttribute("resumen", api.resumenCaja(consultado.toString()));
        modelo.addAttribute("movimientos", api.movimientos(consultado.toString()));
        modelo.addAttribute("categorias", CATEGORIAS_GASTO);
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form", new Formularios.Movimiento("EGRESO", "TELA", "EFECTIVO", null, null, null));
        }
        return "admin/caja";
    }

    @PostMapping
    public String registrar(Formularios.Movimiento form, RedirectAttributes avisos) {
        if (!Acciones.ejecutar(avisos, "Movimiento registrado", () -> api.registrarMovimiento(form))) {
            avisos.addFlashAttribute("form", form);
        }
        return "redirect:/admin/caja";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Movimiento eliminado", () -> api.eliminarMovimiento(id));
        return "redirect:/admin/caja";
    }

    private static YearMonth leerMes(String mes) {
        try {
            return mes == null ? YearMonth.now() : YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }
}
