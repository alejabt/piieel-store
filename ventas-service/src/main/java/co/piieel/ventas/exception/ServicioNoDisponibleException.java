package co.piieel.ventas.exception;

/** Otro microservicio no responde. Se responde como 503. */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
