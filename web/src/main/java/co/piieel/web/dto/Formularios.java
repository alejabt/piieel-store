package co.piieel.web.dto;

import java.math.BigDecimal;
import java.util.List;

/** Lo que llega de los formularios. Los nombres coinciden con los del JSON que espera cada servicio. */
public interface Formularios {

    record Compra(String nombre, String telefono, String ciudad, String direccion, String modalidad) {

        public static Compra vacia() {
            return new Compra(null, null, null, null, "SEPARAR");
        }
    }

    record Producto(String nombre, String descripcion, BigDecimal precioDesde, Integer descuentoPct, Boolean activo,
                    Long lineaId) {
    }

    record Variante(Long productoId, Long tallaBlusaId, Long tallaPantalonId, String color, String descripcion,
                    String pieza, String tela, String genero, BigDecimal precio, Boolean aplicaDescuento,
                    BigDecimal costo, String origen, Integer stock, Integer stockMinimo) {
    }

    record Enlace(String codigo, Long productoId, String plataforma, String destino, Boolean activo) {
    }

    record Usuario(String nombre, String email, String password, String rol, Boolean activo) {
    }

    record Cliente(String nombre, String telefono, String tipo, String empresa, String ciudad, String direccion) {
    }

    record Item(Long varianteId, Integer cantidad, String talla, String personalizacion) {
    }

    record Pedido(Cliente cliente, String canal, String modalidad, List<Item> items, BigDecimal descuento,
                  BigDecimal valorBordado, String fechaEntregaEstimada) {
    }

    record CambiosPedido(String tipo, BigDecimal descuento, BigDecimal valorBordado, String fechaEntregaEstimada,
                         String guiaEnvio, String ciudadEnvio, String direccionEnvio) {
    }

    record Estado(String estado, String guiaEnvio) {
    }

    record Pago(BigDecimal valor, String medio) {
    }

    record Movimiento(String tipo, String categoria, String medio, String concepto, BigDecimal valor, String fecha) {
    }
}
