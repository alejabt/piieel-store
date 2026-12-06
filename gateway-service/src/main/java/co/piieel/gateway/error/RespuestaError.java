package co.piieel.gateway.error;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/** Escribe un error en JSON y termina la petición. */
@Component
public class RespuestaError {

    private final ObjectMapper json;

    public RespuestaError(ObjectMapper json) {
        this.json = json;
    }

    public Mono<Void> escribir(ServerWebExchange intercambio, HttpStatus estado, String mensaje) {
        ServerHttpResponse respuesta = intercambio.getResponse();
        respuesta.setStatusCode(estado);
        respuesta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        ErrorApi error = new ErrorApi(LocalDateTime.now(), estado.value(), estado.name(), mensaje,
                intercambio.getRequest().getURI().getRawPath(), Map.of());
        try {
            DataBuffer cuerpo = respuesta.bufferFactory().wrap(json.writeValueAsBytes(error));
            return respuesta.writeWith(Mono.just(cuerpo));
        } catch (JsonProcessingException e) {
            return Mono.error(e);
        }
    }
}
