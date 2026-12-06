package co.piieel.gateway.seguridad;

import org.springframework.http.HttpMethod;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.List;
import java.util.Set;

/** Quién puede usar cada ruta. Se aplica la primera regla que coincida, así que el orden importa. */
@Component
public class ReglasAcceso {

    public enum Tipo {
        /** No pide token. */
        PUBLICA,
        /** Pide token y uno de los roles indicados. */
        PROTEGIDA,
        /** Solo para llamadas internas entre servicios: nadie la puede usar desde afuera. */
        BLOQUEADA
    }

    public record Regla(Tipo tipo, HttpMethod metodo, PathPattern ruta, Set<String> roles) {

        private boolean coincide(HttpMethod metodoPedido, PathContainer rutaPedida) {
            return (metodo == null || metodo.equals(metodoPedido)) && ruta.matches(rutaPedida);
        }
    }

    private static final Set<String> ADMIN = Set.of("ADMIN");
    private static final Set<String> PERSONAL = Set.of("ADMIN", "VENDEDOR");
    private static final HttpMethod TODOS = null;

    private static final List<Regla> REGLAS = List.of(
            bloqueada("/api/catalogo/variantes/reservar/**"),
            bloqueada("/api/catalogo/variantes/liberar/**"),

            publica(HttpMethod.GET, "/api/catalogo/productos/**"),
            publica(HttpMethod.GET, "/api/catalogo/lineas/**"),
            publica(HttpMethod.GET, "/api/catalogo/tallas/**"),
            publica(HttpMethod.GET, "/api/catalogo/imagenes/**"),
            publica(HttpMethod.GET, "/r/**"),
            publica(HttpMethod.POST, "/api/ventas/pedidos"),
            publica(HttpMethod.POST, "/api/usuarios/auth/login"),

            // La administradora maneja todo; quien vende puede atender pedidos, clientes y stock
            protegida(HttpMethod.DELETE, "/**", ADMIN),
            protegida(TODOS, "/api/usuarios/**", ADMIN),
            protegida(HttpMethod.PATCH, "/api/catalogo/variantes/{id}/stock", PERSONAL),
            protegida(HttpMethod.GET, "/api/catalogo/**", PERSONAL),
            protegida(TODOS, "/api/catalogo/**", ADMIN),
            protegida(TODOS, "/api/ventas/caja/**", ADMIN),
            protegida(TODOS, "/api/ventas/reportes/**", ADMIN),
            protegida(TODOS, "/api/ventas/**", PERSONAL),
            protegida(TODOS, "/**", ADMIN));

    public Regla buscar(HttpMethod metodo, String ruta) {
        // HEAD es un GET sin cuerpo
        HttpMethod equivalente = HttpMethod.HEAD.equals(metodo) ? HttpMethod.GET : metodo;
        PathContainer camino = PathContainer.parsePath(ruta);
        return REGLAS.stream().filter(regla -> regla.coincide(equivalente, camino)).findFirst().orElseThrow();
    }

    private static Regla publica(HttpMethod metodo, String ruta) {
        return new Regla(Tipo.PUBLICA, metodo, patron(ruta), Set.of());
    }

    private static Regla bloqueada(String ruta) {
        return new Regla(Tipo.BLOQUEADA, TODOS, patron(ruta), Set.of());
    }

    private static Regla protegida(HttpMethod metodo, String ruta, Set<String> roles) {
        return new Regla(Tipo.PROTEGIDA, metodo, patron(ruta), roles);
    }

    private static PathPattern patron(String ruta) {
        return PathPatternParser.defaultInstance.parse(ruta);
    }
}
