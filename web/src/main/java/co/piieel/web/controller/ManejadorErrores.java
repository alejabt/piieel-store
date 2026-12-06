package co.piieel.web.controller;

import co.piieel.web.api.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** Muestra una página amable cuando el gateway responde con error. */
@ControllerAdvice
public class ManejadorErrores {

    private final DatosComunes comunes;

    public ManejadorErrores(DatosComunes comunes) {
        this.comunes = comunes;
    }

    @ExceptionHandler(ApiException.class)
    public String errorApi(ApiException error, HttpServletRequest peticion, HttpServletResponse respuesta, Model modelo) {
        if (error.getEstado() == 401) {
            // El token venció: se cierra la sesión para que vuelva a entrar
            SecurityContextHolder.clearContext();
            if (peticion.getSession(false) != null) {
                peticion.getSession(false).invalidate();
            }
            return "redirect:/admin/login?expirada";
        }
        return pagina(error.getEstado(), error.getMessage(), respuesta, modelo);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String fotoMuyGrande(HttpServletResponse respuesta, Model modelo) {
        return pagina(413, "La foto es muy pesada. El máximo es 10 MB por foto.", respuesta, modelo);
    }

    private String pagina(int estado, String mensaje, HttpServletResponse respuesta, Model modelo) {
        respuesta.setStatus(estado);
        // Spring no agrega los datos comunes al modelo cuando atiende un error
        modelo.addAttribute("unidadesCarrito", comunes.unidadesCarrito());
        modelo.addAttribute("whatsapp", comunes.whatsapp());
        modelo.addAttribute("status", estado);
        modelo.addAttribute("mensaje", mensaje);
        return "error";
    }
}
