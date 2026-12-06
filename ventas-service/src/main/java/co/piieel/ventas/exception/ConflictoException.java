package co.piieel.ventas.exception;

/** La petición es válida pero choca con el estado actual (estado no permitido, sin saldo). Se responde como 409. */
public class ConflictoException extends NegocioException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
