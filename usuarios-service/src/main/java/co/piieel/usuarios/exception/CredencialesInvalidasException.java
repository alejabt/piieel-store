package co.piieel.usuarios.exception;

/** Se responde como 401. El mensaje no dice si falló el correo o la contraseña. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}
