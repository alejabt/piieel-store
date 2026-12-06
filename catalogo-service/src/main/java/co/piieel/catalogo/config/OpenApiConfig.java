package co.piieel.catalogo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("PiiEEL Store · Catálogo")
                .version("1.0")
                .description("Productos, tallas, inventario, fotos y enlaces de redes"));
    }
}
