package co.piieel.gateway.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;

/** Errores del propio gateway: ruta que no existe o servicio apagado. Va antes que el manejador de Spring Boot. */
@Component
@Order(-2)
public class ManejadorErrores implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    private final RespuestaError respuesta;

    public ManejadorErrores(RespuestaError respuesta) {
        this.respuesta = respuesta;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange intercambio, Throwable error) {
        if (intercambio.getResponse().isCommitted()) {
            return Mono.error(error);
        }
        HttpStatus estado = HttpStatus.INTERNAL_SERVER_ERROR;
        if (error instanceof ConnectException) {
            estado = HttpStatus.SERVICE_UNAVAILABLE;
        } else if (error instanceof ResponseStatusException conEstado) {
            HttpStatus conocido = HttpStatus.resolve(conEstado.getStatusCode().value());
            estado = conocido == null ? estado : conocido;
        }
        String mensaje = switch (estado) {
            case NOT_FOUND -> "La ruta no existe";
            case SERVICE_UNAVAILABLE, GATEWAY_TIMEOUT -> "El servicio no está disponible, intente más tarde";
            default -> "Ocurrió un error inesperado";
        };
        if (estado.is5xxServerError()) {
            log.warn("{} {}: {}", estado.value(), intercambio.getRequest().getURI().getRawPath(), error.toString());
        }
        return respuesta.escribir(intercambio, estado, mensaje);
    }
}
