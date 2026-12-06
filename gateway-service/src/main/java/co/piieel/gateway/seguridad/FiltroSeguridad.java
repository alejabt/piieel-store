package co.piieel.gateway.seguridad;

import co.piieel.gateway.error.RespuestaError;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Revisa cada petición antes de enrutarla: deja pasar las públicas, exige token y rol en las demás
 * y le informa al servicio de destino quién está haciendo la petición.
 */
@Component
public class FiltroSeguridad implements GlobalFilter, Ordered {

    static final String CABECERA_EMAIL = "X-Usuario-Email";
    static final String CABECERA_ROL = "X-Usuario-Rol";

    /**
     * Solo letras, números y / . _ - en la ruta. Sin esto, "/api/catalogo/productos/../variantes" pasaría
     * como ruta pública aquí y el servicio la entendería como una protegida.
     */
    private static final Pattern RUTA_VALIDA = Pattern.compile("(/[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*)*/?");

    private final ReglasAcceso reglas;
    private final ValidadorJwt validador;
    private final RespuestaError respuesta;

    public FiltroSeguridad(ReglasAcceso reglas, ValidadorJwt validador, RespuestaError respuesta) {
        this.reglas = reglas;
        this.validador = validador;
        this.respuesta = respuesta;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange intercambio, GatewayFilterChain cadena) {
        ServerHttpRequest peticion = intercambio.getRequest();
        String ruta = peticion.getURI().getRawPath();
        if (!RUTA_VALIDA.matcher(ruta).matches()) {
            return respuesta.escribir(intercambio, HttpStatus.BAD_REQUEST, "La ruta no es válida");
        }

        ReglasAcceso.Regla regla = reglas.buscar(peticion.getMethod(), ruta);
        if (regla.tipo() == ReglasAcceso.Tipo.BLOQUEADA) {
            return respuesta.escribir(intercambio, HttpStatus.FORBIDDEN, "Esta operación es solo de uso interno");
        }

        Optional<ValidadorJwt.Sesion> sesion =
                validador.validar(peticion.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        if (regla.tipo() == ReglasAcceso.Tipo.PROTEGIDA) {
            if (sesion.isEmpty()) {
                return respuesta.escribir(intercambio, HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
            }
            if (!regla.roles().contains(sesion.get().rol())) {
                return respuesta.escribir(intercambio, HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
            }
        }

        ServerHttpRequest conUsuario = peticion.mutate().headers(cabeceras -> {
            // Se borran siempre: nadie puede hacerse pasar por el personal enviándolas desde afuera
            cabeceras.remove(CABECERA_EMAIL);
            cabeceras.remove(CABECERA_ROL);
            sesion.ifPresent(s -> {
                cabeceras.set(CABECERA_EMAIL, s.email());
                cabeceras.set(CABECERA_ROL, s.rol());
            });
        }).build();
        return cadena.filter(intercambio.mutate().request(conUsuario).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
