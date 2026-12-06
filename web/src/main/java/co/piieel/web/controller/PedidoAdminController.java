package co.piieel.web.controller;

import co.piieel.web.api.PanelApi;
import co.piieel.web.dto.Formularios;
import co.piieel.web.dto.Ventas;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/pedidos")
public class PedidoAdminController {

    private static final List<String> ESTADOS =
            List.of("PENDIENTE", "SEPARADO", "PAGADO", "ENVIADO", "ENTREGADO", "CANCELADO");

    /** Formulario de venta manual, sin las prendas: esas llegan repetidas, un valor por renglón. */
    public record VentaManual(String nombre, String telefono, String tipo, String empresa, String ciudad,
                              String direccion, String canal, BigDecimal descuento, BigDecimal valorBordado,
                              String fechaEntregaEstimada) {
    }

    private final PanelApi api;

    public PedidoAdminController(PanelApi api) {
        this.api = api;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String estado, @RequestParam(required = false) String desde,
                         @RequestParam(required = false) String hasta, Model modelo) {
        modelo.addAttribute("pedidos", api.pedidos(estado, desde, hasta));
        modelo.addAttribute("estados", ESTADOS);
        modelo.addAttribute("estado", estado);
        modelo.addAttribute("desde", desde);
        modelo.addAttribute("hasta", hasta);
        return "admin/pedidos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model modelo) {
        modelo.addAttribute("variantes", api.variantes().stream().filter(v -> v.productoActivo()).toList());
        modelo.addAttribute("clientes", api.clientes(null));
        if (!modelo.containsAttribute("form")) {
            modelo.addAttribute("form",
                    new VentaManual(null, null, "PERSONA", null, null, null, "PRESENCIAL", null, null, null));
        }
        return "admin/pedido-nuevo";
    }

    @PostMapping
    public String crear(@ModelAttribute("form") VentaManual form, @RequestParam MultiValueMap<String, String> datos,
                        RedirectAttributes avisos) {
        List<Formularios.Item> items = leerPrendas(datos);
        List<Ventas.PedidoCreado> creado = new ArrayList<>();
        boolean exito = Acciones.ejecutar(avisos, "Venta creada. Registra el pago para descontar el inventario", () -> {
            Formularios.Cliente cliente = new Formularios.Cliente(form.nombre(), form.telefono(), form.tipo(),
                    form.empresa(), form.ciudad(), form.direccion());
            creado.add(api.crearPedido(new Formularios.Pedido(cliente, form.canal(), "COMPLETO", items,
                    form.descuento(), form.valorBordado(), form.fechaEntregaEstimada())));
        });
        if (!exito) {
            avisos.addFlashAttribute("form", form);
            return "redirect:/admin/pedidos/nuevo";
        }
        return "redirect:/admin/pedidos/" + creado.getFirst().id();
    }

    /** Las listas crudas evitan que Spring parta por comas un bordado como "Dra. Ana, Pediatría". */
    private static List<Formularios.Item> leerPrendas(MultiValueMap<String, String> datos) {
        List<Formularios.Item> items = new ArrayList<>();
        List<String> variantes = datos.getOrDefault("varianteId", List.of());
        for (int i = 0; i < variantes.size(); i++) {
            if (!variantes.get(i).isBlank()) {
                items.add(new Formularios.Item(Long.valueOf(variantes.get(i)),
                        Integer.valueOf(datos.get("cantidad").get(i)), datos.get("talla").get(i).trim(),
                        datos.get("personalizacion").get(i).trim()));
            }
        }
        return items;
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model modelo) {
        modelo.addAttribute("pedido", api.pedido(id));
        return "admin/pedido";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, Formularios.CambiosPedido cambios, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Pedido actualizado", () -> api.actualizarPedido(id, cambios));
        return "redirect:/admin/pedidos/" + id;
    }

    @PostMapping("/{id}/pagos")
    public String pagar(@PathVariable Long id, Formularios.Pago pago, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Pago registrado", () -> api.registrarPago(id, pago));
        return "redirect:/admin/pedidos/" + id;
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, Formularios.Estado estado, RedirectAttributes avisos) {
        Acciones.ejecutar(avisos, "Estado actualizado", () -> api.cambiarEstado(id, estado));
        return "redirect:/admin/pedidos/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes avisos) {
        boolean eliminado = Acciones.ejecutar(avisos, "Pedido eliminado", () -> api.eliminarPedido(id));
        return eliminado ? "redirect:/admin/pedidos" : "redirect:/admin/pedidos/" + id;
    }
}
