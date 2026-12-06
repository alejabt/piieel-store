package co.piieel.catalogo.repository;

import co.piieel.catalogo.entity.Talla;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TallaRepository extends JpaRepository<Talla, Long> {

    List<Talla> findAllByOrderByOrden();

    Optional<Talla> findByNombreIgnoreCase(String nombre);
}
