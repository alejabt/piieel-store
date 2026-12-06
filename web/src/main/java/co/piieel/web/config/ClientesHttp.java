package co.piieel.web.config;

import co.piieel.web.api.ApiException;
import co.piieel.web.seguridad.UsuarioSesion;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/** Dos clientes hacia el gateway: el de la tienda va sin identificarse y el del panel lleva el token de la sesión. */
@Configuration
public class ClientesHttp {

    private final String gatewayUrl;
    private final ObjectMapper json;

    public ClientesHttp(PropiedadesTienda propiedades, ObjectMapper json) {
        this.gatewayUrl = propiedades.gatewayUrl();
        this.json = json;
    }

    @Bean
    public RestClient clienteTienda(RestClient.Builder builder) {
        return configurar(builder).build();
    }

    @Bean
    public RestClient clientePanel(RestClient.Builder builder) {
        return configurar(builder)
                .requestInterceptor((peticion, cuerpo, ejecucion) -> {
                    UsuarioSesion.actual().ifPresent(u -> peticion.getHeaders().setBearerAuth(u.token()));
                    return ejecucion.execute(peticion, cuerpo);
                })
                .build();
    }

    private RestClient.Builder configurar(RestClient.Builder builder) {
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
        fabrica.setReadTimeout(Duration.ofSeconds(20));
        return builder.baseUrl(gatewayUrl)
                .requestFactory(fabrica)
                .requestInterceptor((peticion, cuerpo, ejecucion) -> {
                    try {
                        return ejecucion.execute(peticion, cuerpo);
                    } catch (IOException e) {
                        throw ApiException.noDisponible();
                    }
                })
                .defaultStatusHandler(HttpStatusCode::isError, (peticion, respuesta) -> {
                    throw leerError(respuesta);
                });
    }

    /** Todos los servicios responden los errores con el mismo JSON: {estado, mensaje, campos...}. */
    private ApiException leerError(ClientHttpResponse respuesta) throws IOException {
        int estado = respuesta.getStatusCode().value();
        try {
            JsonNode error = json.readTree(respuesta.getBody());
            Map<String, String> campos = new LinkedHashMap<>();
            error.path("campos").fields().forEachRemaining(c -> campos.put(c.getKey(), c.getValue().asText()));
            return new ApiException(estado, error.path("mensaje").asText("Ocurrió un error inesperado"), campos);
        } catch (IOException e) {
            return new ApiException(estado, "Ocurrió un error inesperado", Map.of());
        }
    }
}
