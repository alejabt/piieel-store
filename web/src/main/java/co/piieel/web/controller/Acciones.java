package co.piieel.web.controller;

import co.piieel.web.api.ApiException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Ejecuta una operación del panel y deja el resultado como aviso para la página siguiente. */
final class Acciones {

    private Acciones() {
    }

    /** @return true si salió bien */
    static boolean ejecutar(RedirectAttributes avisos, String exito, Runnable operacion) {
        try {
            operacion.run();
            avisos.addFlashAttribute("exito", exito);
            return true;
        } catch (ApiException e) {
            if (e.getEstado() == 401) {
                throw e; // sesión vencida: la atiende ManejadorErrores
            }
            avisos.addFlashAttribute("error", e.detalle());
            return false;
        }
    }
}
