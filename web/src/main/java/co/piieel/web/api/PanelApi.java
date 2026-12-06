package co.piieel.web.api;

import co.piieel.web.dto.Catalogo;
import co.piieel.web.dto.Formularios;
import co.piieel.web.dto.Usuarios;
import co.piieel.web.dto.Ventas;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/** Operaciones del panel: cada petición lleva el token de quien inició sesión. */
@Component
public class PanelApi {

    private static final String CATALOGO = "/api/catalogo";
    private static final String VENTAS = "/api/ventas";
    private static final String USUARIOS = "/api/usuarios/usuarios";

    private final RestClient http;

    public PanelApi(RestClient clientePanel) {
        this.http = clientePanel;
    }

    // ---------- catálogo ----------

    public List<Catalogo.Producto> productos() {
        return http.get().uri(CATALOGO + "/productos?incluirInactivos=true").retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public Catalogo.ProductoDetalle producto(Long id) {
        return http.get().uri(CATALOGO + "/productos/{id}", id).retrieve().body(Catalogo.ProductoDetalle.class);
    }

    public Catalogo.Producto crearProducto(Formularios.Producto datos) {
        return enviar(HttpMethod.POST, CATALOGO + "/productos", datos, Catalogo.Producto.class);
    }

    public void actualizarProducto(Long id, Formularios.Producto datos) {
        enviar(HttpMethod.PUT, CATALOGO + "/productos/{id}", datos, Void.class, id);
    }

    public void eliminarProducto(Long id) {
        eliminar(CATALOGO + "/productos/{id}", id);
    }

    public void subirFoto(Long productoId, MultipartFile archivo, String color) {
        MultiValueMap<String, Object> partes = new LinkedMultiValueMap<>();
        partes.add("archivo", archivo.getResource());
        if (color != null) {
            partes.add("color", color);
        }
        http.post().uri(CATALOGO + "/productos/{id}/imagenes", productoId).body(partes).retrieve().toBodilessEntity();
    }

    public void eliminarFoto(Long productoId, Long imagenId) {
        eliminar(CATALOGO + "/productos/{id}/imagenes/{imagenId}", productoId, imagenId);
    }

    public List<Catalogo.Variante> variantes() {
        return http.get().uri(CATALOGO + "/variantes").retrieve().body(new ParameterizedTypeReference<>() {
        });
    }

    public List<Catalogo.Variante> variantes(Long productoId) {
        return http.get().uri(CATALOGO + "/variantes?productoId={id}", productoId).retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public Catalogo.Variante variante(Long id) {
        return http.get().uri(CATALOGO + "/variantes/{id}", id).retrieve().body(Catalogo.Variante.class);
    }

    public void crearVariante(Formularios.Variante datos) {
        enviar(HttpMethod.POST, CATALOGO + "/variantes", datos, Void.class);
    }

    public void actualizarVariante(Long id, Formularios.Variante datos) {
        enviar(HttpMethod.PUT, CATALOGO + "/variantes/{id}", datos, Void.class, id);
    }

    public Catalogo.Variante ajustarStock(Long id, int cambio) {
        return enviar(HttpMethod.PATCH, CATALOGO + "/variantes/{id}/stock", Map.of("cambio", cambio),
                Catalogo.Variante.class, id);
    }

    public void eliminarVariante(Long id) {
        eliminar(CATALOGO + "/variantes/{id}", id);
    }

    public List<Catalogo.Enlace> enlaces() {
        return http.get().uri(CATALOGO + "/enlaces").retrieve().body(new ParameterizedTypeReference<>() {
        });
    }

    public Catalogo.Enlace enlace(Long id) {
        return http.get().uri(CATALOGO + "/enlaces/{id}", id).retrieve().body(Catalogo.Enlace.class);
    }

    public void crearEnlace(Formularios.Enlace datos) {
        enviar(HttpMethod.POST, CATALOGO + "/enlaces", datos, Void.class);
    }

    public void actualizarEnlace(Long id, Formularios.Enlace datos) {
        enviar(HttpMethod.PUT, CATALOGO + "/enlaces/{id}", datos, Void.class, id);
    }

    public void eliminarEnlace(Long id) {
        eliminar(CATALOGO + "/enlaces/{id}", id);
    }

    // ---------- ventas ----------

    public Ventas.Panel panel() {
        return http.get().uri(VENTAS + "/reportes/panel").retrieve().body(Ventas.Panel.class);
    }

    public List<Ventas.PedidoResumen> pedidos(String estado, String desde, String hasta) {
        return http.get().uri(constructor -> {
            constructor.path(VENTAS + "/pedidos");
            if (estado != null) {
                constructor.queryParam("estado", estado);
            }
            if (desde != null) {
                constructor.queryParam("desde", desde);
            }
            if (hasta != null) {
                constructor.queryParam("hasta", hasta);
            }
            return constructor.build();
        }).retrieve().body(new ParameterizedTypeReference<>() {
        });
    }

    public Ventas.Pedido pedido(Long id) {
        return http.get().uri(VENTAS + "/pedidos/{id}", id).retrieve().body(Ventas.Pedido.class);
    }

    public Ventas.PedidoCreado crearPedido(Formularios.Pedido datos) {
        return enviar(HttpMethod.POST, VENTAS + "/pedidos", datos, Ventas.PedidoCreado.class);
    }

    public void actualizarPedido(Long id, Formularios.CambiosPedido datos) {
        enviar(HttpMethod.PUT, VENTAS + "/pedidos/{id}", datos, Void.class, id);
    }

    public void cambiarEstado(Long id, Formularios.Estado datos) {
        enviar(HttpMethod.PATCH, VENTAS + "/pedidos/{id}/estado", datos, Void.class, id);
    }

    public Ventas.Pedido registrarPago(Long id, Formularios.Pago datos) {
        return enviar(HttpMethod.POST, VENTAS + "/pedidos/{id}/pagos", datos, Ventas.Pedido.class, id);
    }

    public void eliminarPedido(Long id) {
        eliminar(VENTAS + "/pedidos/{id}", id);
    }

    public List<Ventas.Cliente> clientes(String buscar) {
        return http.get().uri(VENTAS + "/clientes?buscar={texto}", buscar == null ? "" : buscar).retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public Ventas.Cliente cliente(Long id) {
        return http.get().uri(VENTAS + "/clientes/{id}", id).retrieve().body(Ventas.Cliente.class);
    }

    public void crearCliente(Formularios.Cliente datos) {
        enviar(HttpMethod.POST, VENTAS + "/clientes", datos, Void.class);
    }

    public void actualizarCliente(Long id, Formularios.Cliente datos) {
        enviar(HttpMethod.PUT, VENTAS + "/clientes/{id}", datos, Void.class, id);
    }

    public Ventas.ResumenCaja resumenCaja(String mes) {
        return http.get().uri(VENTAS + "/caja/resumen?mes={mes}", mes).retrieve().body(Ventas.ResumenCaja.class);
    }

    public List<Ventas.Movimiento> movimientos(String mes) {
        return http.get().uri(VENTAS + "/caja/movimientos?mes={mes}", mes).retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    public void registrarMovimiento(Formularios.Movimiento datos) {
        enviar(HttpMethod.POST, VENTAS + "/caja/movimientos", datos, Void.class);
    }

    public void eliminarMovimiento(Long id) {
        eliminar(VENTAS + "/caja/movimientos/{id}", id);
    }

    // ---------- usuarios ----------

    public List<Usuarios.Usuario> usuarios() {
        return http.get().uri(USUARIOS).retrieve().body(new ParameterizedTypeReference<>() {
        });
    }

    public Usuarios.Usuario usuario(Long id) {
        return http.get().uri(USUARIOS + "/{id}", id).retrieve().body(Usuarios.Usuario.class);
    }

    public void crearUsuario(Formularios.Usuario datos) {
        enviar(HttpMethod.POST, USUARIOS, datos, Void.class);
    }

    public void actualizarUsuario(Long id, Formularios.Usuario datos) {
        enviar(HttpMethod.PUT, USUARIOS + "/{id}", datos, Void.class, id);
    }

    public void eliminarUsuario(Long id) {
        eliminar(USUARIOS + "/{id}", id);
    }

    // ---------- comunes ----------

    private <T> T enviar(HttpMethod metodo, String ruta, Object cuerpo, Class<T> tipo, Object... variables) {
        return http.method(metodo).uri(ruta, variables).body(cuerpo).retrieve().body(tipo);
    }

    private void eliminar(String ruta, Object... variables) {
        http.delete().uri(ruta, variables).retrieve().toBodilessEntity();
    }
}
