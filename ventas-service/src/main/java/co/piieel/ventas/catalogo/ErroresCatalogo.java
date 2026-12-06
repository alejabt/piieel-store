package co.piieel.ventas.catalogo;

import co.piieel.ventas.exception.ConflictoException;
import co.piieel.ventas.exception.DatosInvalidosException;
import co.piieel.ventas.exception.RecursoNoEncontradoException;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

/** Traduce los errores de negocio de catálogo a los de ventas, conservando el mensaje original. */
@Component
public class ErroresCatalogo implements ErrorDecoder {

    private final ErrorDecoder porDefecto = new Default();
    private final ObjectMapper json;

    public ErroresCatalogo(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public Exception decode(String metodo, Response respuesta) {
        return switch (respuesta.status()) {
            case 400 -> new DatosInvalidosException(mensaje(respuesta));
            case 404 -> new RecursoNoEncontradoException(mensaje(respuesta));
            case 409 -> new ConflictoException(mensaje(respuesta));
            default -> porDefecto.decode(metodo, respuesta);
        };
    }

    private String mensaje(Response respuesta) {
        if (respuesta.body() != null) {
            try (InputStream cuerpo = respuesta.body().asInputStream()) {
                return json.readTree(cuerpo).path("mensaje").asText("El catálogo rechazó la operación");
            } catch (IOException e) {
                // sin cuerpo legible se usa el mensaje genérico
            }
        }
        return "El catálogo rechazó la operación";
    }
}
