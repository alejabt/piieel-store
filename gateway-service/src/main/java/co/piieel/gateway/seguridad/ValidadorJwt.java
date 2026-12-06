package co.piieel.gateway.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Comprueba la firma y el vencimiento de los tokens que entrega usuarios-service. */
@Component
public class ValidadorJwt {

    public record Sesion(String email, String rol) {
    }

    private static final String PREFIJO = "Bearer ";

    private final JwtParser lector;

    public ValidadorJwt(@Value("${piieel.jwt.secreto}") String secreto) {
        this.lector = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)))
                .requireIssuer("piieel-usuarios")
                .build();
    }

    /** @param autorizacion valor de la cabecera Authorization; vacío si falta, está vencido o fue alterado */
    public Optional<Sesion> validar(String autorizacion) {
        if (autorizacion == null || !autorizacion.startsWith(PREFIJO)) {
            return Optional.empty();
        }
        try {
            Claims datos = lector.parseSignedClaims(autorizacion.substring(PREFIJO.length()).trim()).getPayload();
            String rol = datos.get("rol", String.class);
            return rol == null ? Optional.empty() : Optional.of(new Sesion(datos.getSubject(), rol));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
