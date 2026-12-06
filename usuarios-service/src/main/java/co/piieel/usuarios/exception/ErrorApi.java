package co.piieel.usuarios.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error de la API. "campos" solo trae datos en los errores de validación. */
public record ErrorApi(LocalDateTime fecha, int estado, String error, String mensaje, String ruta,
                       Map<String, String> campos) {
}
