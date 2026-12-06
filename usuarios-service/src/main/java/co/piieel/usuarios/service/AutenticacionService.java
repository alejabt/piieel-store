package co.piieel.usuarios.service;

import co.piieel.usuarios.dto.LoginRequest;
import co.piieel.usuarios.dto.LoginResponse;

public interface AutenticacionService {

    /** Tras 5 contraseñas incorrectas seguidas, la cuenta se bloquea 15 minutos. */
    LoginResponse login(LoginRequest datos);
}
