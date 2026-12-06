package co.piieel.gateway.error;

import java.time.LocalDateTime;
import java.util.Map;

/** Mismo formato de error que usan los demás servicios. */
public record ErrorApi(LocalDateTime fecha, int estado, String error, String mensaje, String ruta,
                       Map<String, String> campos) {
}
