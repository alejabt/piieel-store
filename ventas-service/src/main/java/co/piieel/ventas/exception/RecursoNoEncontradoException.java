package co.piieel.ventas.exception;

/** Se responde como 404. */
public class RecursoNoEncontradoException extends NegocioException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
