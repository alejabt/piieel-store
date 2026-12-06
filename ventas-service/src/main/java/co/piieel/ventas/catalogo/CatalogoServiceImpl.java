package co.piieel.ventas.catalogo;

import co.piieel.ventas.exception.NegocioException;
import co.piieel.ventas.exception.ServicioNoDisponibleException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoServiceImpl implements CatalogoService {

    private static final Logger log = LoggerFactory.getLogger(CatalogoServiceImpl.class);
    private static final String CATALOGO = "catalogo";

    private final CatalogoClient cliente;

    public CatalogoServiceImpl(CatalogoClient cliente) {
        this.cliente = cliente;
    }

    @Override
    @CircuitBreaker(name = CATALOGO, fallbackMethod = "sinVariante")
    public VarianteCatalogo variante(Long id) {
        return cliente.variante(id);
    }

    @Override
    @CircuitBreaker(name = CATALOGO, fallbackMethod = "sinEncargo")
    public VarianteCatalogo encargo(Long id, String talla) {
        return cliente.encargo(id, talla);
    }

    @Override
    @CircuitBreaker(name = CATALOGO, fallbackMethod = "sinStockBajo")
    public List<VarianteCatalogo> stockBajo() {
        return cliente.stockBajo();
    }

    @Override
    @CircuitBreaker(name = CATALOGO, fallbackMethod = "sinMoverStock")
    public void reservar(List<ItemStock> items) {
        cliente.reservar(items);
    }

    @Override
    @CircuitBreaker(name = CATALOGO, fallbackMethod = "sinMoverStock")
    public void liberar(List<ItemStock> items) {
        cliente.liberar(items);
    }

    // Resilience4j exige que cada fallback reciba y devuelva lo mismo que el método que reemplaza

    private VarianteCatalogo sinVariante(Long id, Throwable causa) {
        throw traducir(causa);
    }

    private VarianteCatalogo sinEncargo(Long id, String talla, Throwable causa) {
        throw traducir(causa);
    }

    private List<VarianteCatalogo> sinStockBajo(Throwable causa) {
        throw traducir(causa);
    }

    private void sinMoverStock(List<ItemStock> items, Throwable causa) {
        throw traducir(causa);
    }

    /** "No hay stock" o "no existe" son respuestas válidas de catálogo, no una caída del servicio. */
    private static RuntimeException traducir(Throwable causa) {
        if (causa instanceof NegocioException negocio) {
            return negocio;
        }
        log.warn("catalogo-service no está disponible: {}", causa.toString());
        return new ServicioNoDisponibleException("El catálogo no está disponible en este momento, intente más tarde");
    }
}
