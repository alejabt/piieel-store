package co.piieel.web.api;

import java.util.Map;

/** Error que devolvió el gateway, con el mensaje listo para mostrar. */
public class ApiException extends RuntimeException {

    private final int estado;
    private final transient Map<String, String> campos;

    public ApiException(int estado, String mensaje, Map<String, String> campos) {
        super(mensaje);
        this.estado = estado;
        this.campos = campos;
    }

    public static ApiException noDisponible() {
        return new ApiException(503, "El servicio no está disponible en este momento, intente más tarde", Map.of());
    }

    public int getEstado() {
        return estado;
    }

    public Map<String, String> getCampos() {
        return campos;
    }

    /** Mensaje general más el detalle de cada campo con error. */
    public String detalle() {
        return campos.isEmpty() ? getMessage() : getMessage() + ": " + String.join(". ", campos.values());
    }
}
