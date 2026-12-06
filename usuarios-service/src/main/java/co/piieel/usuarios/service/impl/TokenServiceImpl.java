package co.piieel.usuarios.service.impl;

import co.piieel.usuarios.entity.Usuario;
import co.piieel.usuarios.service.TokenService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/** Firma los JWT con HS256. El gateway los valida con el mismo secreto. */
@Service
public class TokenServiceImpl implements TokenService {

    private static final String EMISOR = "piieel-usuarios";

    private final SecretKey clave;
    private final Duration duracion;

    public TokenServiceImpl(@Value("${piieel.jwt.secreto}") String secreto,
                            @Value("${piieel.jwt.duracion}") Duration duracion) {
        // HS256 exige un secreto de mínimo 32 caracteres; si es más corto, el servicio no arranca
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracion = duracion;
    }

    @Override
    public Token generar(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(duracion);
        String valor = Jwts.builder()
                .issuer(EMISOR)
                .subject(usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expira))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
        return new Token(valor, expira);
    }
}
