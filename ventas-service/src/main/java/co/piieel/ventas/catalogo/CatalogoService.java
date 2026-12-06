package co.piieel.ventas.catalogo;

import java.util.List;

/**
 * Acceso a catalogo-service protegido con circuit breaker: si catálogo está caído o no responde,
 * todas las operaciones lanzan ServicioNoDisponibleException (503) sin quedarse esperando.
 */
public interface CatalogoService {

    VarianteCatalogo variante(Long id);

    /** La misma prenda en una talla que no está en el inventario. */
    VarianteCatalogo encargo(Long id, String talla);

    List<VarianteCatalogo> stockBajo();

    void reservar(List<ItemStock> items);

    void liberar(List<ItemStock> items);
}
