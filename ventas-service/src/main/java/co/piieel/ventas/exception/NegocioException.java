package co.piieel.ventas.exception;

/** Base de los errores que se explican a quien usa el sistema. No cuentan como falla para el circuit breaker. */
public abstract class NegocioException extends RuntimeException {

    protected NegocioException(String mensaje) {
        super(mensaje);
    }
}
