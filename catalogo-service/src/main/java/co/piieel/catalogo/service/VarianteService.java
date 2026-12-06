package co.piieel.catalogo.service;

import co.piieel.catalogo.dto.ItemStockRequest;
import co.piieel.catalogo.dto.VarianteRequest;
import co.piieel.catalogo.dto.VarianteResponse;

import java.util.List;

public interface VarianteService {

    /** @param productoId null para traer las de todos los productos */
    List<VarianteResponse> listar(Long productoId);

    List<VarianteResponse> listarStockBajo();

    VarianteResponse buscar(Long id);

    /**
     * Cotiza la misma prenda en otra talla para mandarla a hacer.
     *
     * @param talla "M", o "M-L" si la blusa y el pantalón van en tallas distintas
     */
    VarianteResponse cotizarEncargo(Long id, String talla);

    VarianteResponse crear(VarianteRequest datos);

    VarianteResponse actualizar(Long id, VarianteRequest datos);

    /** @param cambio unidades que entran (positivo) o salen (negativo) */
    VarianteResponse ajustarStock(Long id, int cambio);

    void eliminar(Long id);

    /** Descuenta todo o nada: si una sola prenda no alcanza, no se toca el stock de ninguna. */
    void reservar(List<ItemStockRequest> items);

    void liberar(List<ItemStockRequest> items);
}
