package co.piieel.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuración propia de la web (application.yml, sección "piieel").
 *
 * @param gatewayUrl dirección interna del gateway
 * @param whatsapp   celular de la tienda, con indicativo
 * @param guiaTallas medidas del cuerpo en centímetros que se muestran en /tallas
 */
@ConfigurationProperties("piieel")
public record PropiedadesTienda(String gatewayUrl, String whatsapp, List<Medida> guiaTallas) {

    public record Medida(String talla, String busto, String cintura, String cadera) {
    }
}
