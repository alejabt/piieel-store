package co.piieel.web.api;

import co.piieel.web.dto.Catalogo;
import co.piieel.web.dto.Formularios;
import co.piieel.web.dto.Usuarios;
import co.piieel.web.dto.Ventas;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Lo que puede consultar cualquier persona, sin iniciar sesión. */
@Component
public class TiendaApi {

    private final RestClient http;

    public TiendaApi(RestClient clienteTienda) {
        this.http = clienteTienda;
    }

    public List<Catalogo.Linea> lineas() {
        return http.get().uri("/api/catalogo/lineas").retrieve().body(new ParameterizedTypeReference<>() {
        });
    }

    public List<Catalogo.Talla> tallas() {
        return http.get().uri("/api/catalogo/tallas").retrieve().body(new ParameterizedTypeReference<>() {
        });
    }

    /** Los filtros vacíos se ignoran. */
    public List<Catalogo.Producto> productos(String linea, String talla, boolean descuento, String orden) {
        return http.get()
                .uri("/api/catalogo/productos?linea={l}&talla={t}&descuento={d}&orden={o}",
                        texto(linea), texto(talla), descuento, texto(orden))
                .retrieve().body(new ParameterizedTypeReference<>() {
                });
    }

    public Catalogo.ProductoDetalle producto(Long id) {
        return http.get().uri("/api/catalogo/productos/{id}", id).retrieve().body(Catalogo.ProductoDetalle.class);
    }

    public ResponseEntity<byte[]> imagen(String archivo) {
        return http.get().uri("/api/catalogo/imagenes/{archivo}", archivo).retrieve().toEntity(byte[].class);
    }

    public Ventas.PedidoCreado crearPedido(Formularios.Pedido pedido) {
        return http.post().uri("/api/ventas/pedidos").body(pedido).retrieve().body(Ventas.PedidoCreado.class);
    }

    public Usuarios.Login login(String email, String password) {
        return http.post().uri("/api/usuarios/auth/login").body(Map.of("email", email, "password", password))
                .retrieve().body(Usuarios.Login.class);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
