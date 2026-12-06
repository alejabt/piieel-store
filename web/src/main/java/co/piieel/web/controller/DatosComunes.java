package co.piieel.web.controller;

import co.piieel.web.carrito.Carrito;
import co.piieel.web.config.PropiedadesTienda;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos que necesitan todas las páginas. */
@ControllerAdvice
public class DatosComunes {

    private final Carrito carrito;
    private final PropiedadesTienda propiedades;

    public DatosComunes(Carrito carrito, PropiedadesTienda propiedades) {
        this.carrito = carrito;
        this.propiedades = propiedades;
    }

    /** Un campo que se deja en blanco llega como null y no como texto vacío. */
    @InitBinder
    public void limpiarTextos(WebDataBinder enlazador) {
        enlazador.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @ModelAttribute("ruta")
    public String ruta(HttpServletRequest peticion) {
        return peticion.getRequestURI();
    }

    @ModelAttribute("unidadesCarrito")
    public int unidadesCarrito() {
        return carrito.getUnidades();
    }

    /** Configuración de la tienda: celulares e Instagram del pie de página. */
    @ModelAttribute("tienda")
    public PropiedadesTienda tienda() {
        return propiedades;
    }
}
