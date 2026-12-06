package co.piieel.catalogo.repository;

import co.piieel.catalogo.entity.EnlaceCampana;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EnlaceCampanaRepository extends JpaRepository<EnlaceCampana, Long> {

    @EntityGraph(attributePaths = "producto")
    List<EnlaceCampana> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "producto")
    Optional<EnlaceCampana> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    @Modifying
    @Query("update EnlaceCampana e set e.clics = e.clics + 1 where e.id = :id")
    void sumarClic(Long id);
}
