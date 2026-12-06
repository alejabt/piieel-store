package co.piieel.usuarios.dto;

import co.piieel.usuarios.entity.Rol;

import java.time.Instant;

public record LoginResponse(String token, String tipo, Instant expira, Long id, String nombre, String email, Rol rol) {
}
