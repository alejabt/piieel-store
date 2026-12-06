package co.piieel.catalogo.repository;

import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.entity.Variante;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

/** Condiciones que se combinan para filtrar el catálogo. */
public final class ProductoFiltros {

    private ProductoFiltros() {
    }

    public static Specification<Producto> activo() {
        return (producto, consulta, cb) -> cb.isTrue(producto.get("activo"));
    }

    public static Specification<Producto> deLinea(String linea) {
        return (producto, consulta, cb) -> cb.equal(cb.lower(producto.get("linea").get("nombre")), linea.toLowerCase());
    }

    public static Specification<Producto> conDescuento() {
        return (producto, consulta, cb) -> cb.greaterThan(producto.get("descuentoPct"), 0);
    }

    /** Tiene al menos una prenda disponible en la talla, sea en la blusa o en el pantalón. */
    public static Specification<Producto> conTallaDisponible(String talla) {
        return (producto, consulta, cb) -> {
            Subquery<Long> existe = consulta.subquery(Long.class);
            Root<Variante> variante = existe.from(Variante.class);
            var blusa = variante.join("tallaBlusa", JoinType.LEFT);
            var pantalon = variante.join("tallaPantalon", JoinType.LEFT);
            existe.select(variante.get("id")).where(
                    cb.equal(variante.get("producto"), producto),
                    cb.greaterThan(variante.get("stock"), 0),
                    cb.or(cb.equal(cb.lower(blusa.get("nombre")), talla.toLowerCase()),
                            cb.equal(cb.lower(pantalon.get("nombre")), talla.toLowerCase())));
            return cb.exists(existe);
        };
    }
}
