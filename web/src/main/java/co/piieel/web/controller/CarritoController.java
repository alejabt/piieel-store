package co.piieel.web.controller;

import co.piieel.web.api.ApiException;
import co.piieel.web.carrito.Carrito;
import co.piieel.web.carrito.CarritoService;
import co.piieel.web.carrito.LineaCarrito;
import co.piieel.web.dto.Formularios;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Controller
public class CarritoController {

    private final Carrito carrito;
    private final CarritoService servicio;

    public CarritoController(Carrito carrito, CarritoService servicio) {
        this.carrito = carrito;
        this.servicio = servicio;
    }

    @GetMapping("/carrito")
    public String ver(Model modelo) {
        List<LineaCarrito> lineas = servicio.lineas();
        BigDecimal sinDescuento = sumar(lineas.stream().map(LineaCarrito::getTotalSinDescuento).toList());
        BigDecimal total = sumar(lineas.stream().map(LineaCarrito::getTotal).toList());
        modelo.addAttribute("lineas", lineas);
        modelo.addAttribute("descuento", sinDescuento.subtract(total));
        modelo.addAttribute("total", total);
        modelo.addAttribute("mitad", total.divide(BigDecimal.valueOf(2), 0, RoundingMode.CEILING));
        modelo.addAttribute("unidadesCarrito", carrito.getUnidades());
        if (!modelo.containsAttribute("compra")) {
            modelo.addAttribute("compra", Formularios.Compra.vacia());
            modelo.addAttribute("campos", Map.of());
        }
        return "tienda/carrito";
    }

    @PostMapping("/carrito")
    public String agregar(@RequestParam Long productoId, @RequestParam Long varianteId,
                          @RequestParam(required = false) String talla, @RequestParam(defaultValue = "1") int cantidad,
                          @RequestParam(required = false) String personalizacion, RedirectAttributes avisos) {
        boolean agregada = Acciones.ejecutar(avisos, "Agregamos la prenda a tu carrito",
                () -> servicio.agregar(productoId, varianteId, talla, cantidad, personalizacion));
        return agregada ? "redirect:/carrito" : "redirect:/catalogo";
    }

    @PostMapping("/carrito/{numero}/cantidad")
    public String cambiarCantidad(@PathVariable int numero, @RequestParam int cantidad) {
        carrito.cambiarCantidad(numero, cantidad);
        return "redirect:/carrito";
    }

    @PostMapping("/carrito/{numero}/quitar")
    public String quitar(@PathVariable int numero) {
        carrito.quitar(numero);
        return "redirect:/carrito";
    }

    @PostMapping("/carrito/enviar")
    public String enviar(Formularios.Compra compra, RedirectAttributes avisos) {
        if (carrito.getItems().isEmpty()) {
            return "redirect:/carrito";
        }
        try {
            servicio.enviar(compra);
            return "redirect:/pedido-enviado";
        } catch (ApiException e) {
            avisos.addFlashAttribute("compra", compra);
            avisos.addFlashAttribute("campos", e.getCampos());
            avisos.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito#datos";
        }
    }

    @GetMapping("/pedido-enviado")
    public String enviado(Model modelo) {
        if (carrito.getUltimoPedido() == null) {
            return "redirect:/";
        }
        modelo.addAttribute("pedido", carrito.getUltimoPedido());
        return "tienda/enviado";
    }

    private static BigDecimal sumar(List<BigDecimal> valores) {
        return valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
