package co.piieel.catalogo.repository;

import co.piieel.catalogo.entity.Linea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LineaRepository extends JpaRepository<Linea, Long> {

    Optional<Linea> findByNombreIgnoreCase(String nombre);
}
