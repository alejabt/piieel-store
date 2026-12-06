package co.piieel.usuarios.exception;

/** Datos incorrectos que no se detectan con anotaciones de validación. Se responde como 400. */
public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
