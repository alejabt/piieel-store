package co.piieel.web.dto;

/** Respuestas de usuarios-service que usa la web. */
public interface Usuarios {

    record Login(String token, Long id, String nombre, String email, String rol) {
    }

    record Usuario(Long id, String nombre, String email, String rol, boolean activo, boolean bloqueado) {
    }
}
