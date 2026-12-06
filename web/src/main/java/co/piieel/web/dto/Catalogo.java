package co.piieel.web.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/** Respuestas de catalogo-service que usa la web. */
public interface Catalogo {

    record Linea(Long id, String nombre, String descripcion) {
    }

    record Talla(Long id, String nombre, Integer orden) {
    }

    record Producto(Long id, String nombre, String descripcion, BigDecimal precioDesde, int descuentoPct,
                    BigDecimal precioDesdeFinal, boolean activo, Linea linea, String imagen, List<String> colores,
                    List<String> tallas, int stockTotal) {
    }

    record ProductoDetalle(Long id, String nombre, String descripcion, BigDecimal precioDesde, int descuentoPct,
                           BigDecimal precioDesdeFinal, boolean activo, Linea linea, List<ColorProducto> colores,
                           List<Imagen> imagenesGenerales) {
    }

    record ColorProducto(String color, List<Imagen> imagenes, List<VarianteTienda> variantes) {
    }

    record Imagen(Long id, String color, String archivo, int orden) {
    }

    record VarianteTienda(Long id, String talla, String color, String descripcion, String pieza, String tela,
                          String genero, BigDecimal precio, BigDecimal precioFinal, int stock) implements Serializable {
    }

    record Variante(Long id, Long productoId, String productoNombre, boolean productoActivo, Talla tallaBlusa,
                    Talla tallaPantalon, String talla, String color, String descripcion, String pieza, String tela,
                    String genero, BigDecimal precio, boolean aplicaDescuento, BigDecimal precioFinal,
                    BigDecimal costo, String origen, int stock, int stockMinimo) {
    }

    record Enlace(Long id, String codigo, String url, Long productoId, String productoNombre, String plataforma,
                  String destino, long clics, boolean activo) {
    }
}
