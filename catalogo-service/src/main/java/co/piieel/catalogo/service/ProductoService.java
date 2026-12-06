package co.piieel.catalogo.service;

import co.piieel.catalogo.dto.ProductoDetalleResponse;
import co.piieel.catalogo.dto.ProductoRequest;
import co.piieel.catalogo.dto.ProductoResponse;

import java.util.List;

public interface ProductoService {

    /**
     * @param linea            nombre de la línea, o null para todas
     * @param talla            nombre de la talla con stock, o null para todas
     * @param descuento        true para ver solo productos en descuento
     * @param orden            nombre, precio_asc, precio_desc o recientes
     * @param incluirInactivos solo para el personal de la tienda
     */
    List<ProductoResponse> listar(String linea, String talla, Boolean descuento, String orden, boolean incluirInactivos);

    ProductoDetalleResponse buscar(Long id, boolean incluirInactivos);

    ProductoResponse crear(ProductoRequest datos);

    ProductoResponse actualizar(Long id, ProductoRequest datos);

    /** Si ya tiene inventario solo lo desactiva, para conservar el historial; si no, lo borra. */
    void eliminar(Long id);
}
