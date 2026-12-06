package co.piieel.catalogo.repository;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;
import co.piieel.catalogo.entity.Variante;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface VarianteRepository extends JpaRepository<Variante, Long> {

    @EntityGraph(attributePaths = {"producto", "tallaBlusa", "tallaPantalon"})
    List<Variante> findAllByOrderById();

    @EntityGraph(attributePaths = {"producto", "tallaBlusa", "tallaPantalon"})
    List<Variante> findByProductoIdOrderById(Long productoId);

    @EntityGraph(attributePaths = {"producto", "tallaBlusa", "tallaPantalon"})
    @Query("select v from Variante v where v.stock <= v.stockMinimo and v.producto.activo = true order by v.stock, v.id")
    List<Variante> buscarStockBajo();

    boolean existsByProductoId(Long productoId);

    boolean existsByTallaBlusaIdOrTallaPantalonId(Long tallaBlusaId, Long tallaPantalonId);

    @Query("select min(v.precio) from Variante v where v.producto.id = :productoId")
    BigDecimal precioMinimo(Long productoId);

    @Query("select min(v.precio) from Variante v where v.producto.id = :productoId and v.pieza = :pieza")
    BigDecimal precioMinimo(Long productoId, Pieza pieza);

    /** Precio de referencia para mandar a hacer la misma prenda en otra talla. */
    @Query("""
            select max(v.precio) from Variante v
            where v.producto.id = :productoId and v.color = :color and v.tela = :tela
              and v.pieza = :pieza and v.genero = :genero""")
    BigDecimal precioMaximo(Long productoId, String color, Tela tela, Pieza pieza, Genero genero);

    /**
     * Suma o resta unidades en una sola sentencia: si dos personas compran la última prenda
     * a la vez, solo una lo logra. Devuelve 0 si la variante no existe o no alcanza el stock.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Variante v set v.stock = v.stock + :cambio where v.id = :id and v.stock + :cambio >= 0")
    int cambiarStock(Long id, int cambio);
}
