package co.piieel.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuración propia de la web (application.yml, sección "piieel").
 *
 * @param gatewayUrl dirección interna del gateway
 * @param whatsapp   celular que recibe los pedidos, con indicativo
 * @param whatsapp2  segundo celular de contacto, con indicativo
 * @param instagram  usuario de Instagram, sin la arroba
 * @param guiaTallas medidas de las prendas que se muestran en /tallas
 */
@ConfigurationProperties("piieel")
public record PropiedadesTienda(String gatewayUrl, String whatsapp, String whatsapp2, String instagram,
                                GuiaTallas guiaTallas) {

    public record GuiaTallas(List<String> tallas, List<Medida> blusa, List<Medida> pantalon) {
    }

    /** @param cm un valor por cada talla de la guía, en el mismo orden */
    public record Medida(String nombre, List<String> cm) {
    }
}
