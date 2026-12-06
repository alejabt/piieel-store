package co.piieel.usuarios.service;

import co.piieel.usuarios.entity.Usuario;

import java.time.Instant;

public interface TokenService {

    record Token(String valor, Instant expira) {
    }

    Token generar(Usuario usuario);
}
