package co.piieel.catalogo.repository;

import co.piieel.catalogo.entity.ImagenProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ImagenProductoRepository extends JpaRepository<ImagenProducto, Long> {

    Optional<ImagenProducto> findByIdAndProductoId(Long id, Long productoId);

    @Query("select coalesce(max(i.orden), 0) from ImagenProducto i where i.producto.id = :productoId")
    int ultimoOrden(Long productoId);
}
