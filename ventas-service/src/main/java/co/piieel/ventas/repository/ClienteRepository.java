package co.piieel.ventas.repository;

import co.piieel.ventas.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByTelefono(String telefono);

    @Query("""
            select c from Cliente c
            where :texto = '' or lower(c.nombre) like lower(concat('%', :texto, '%'))
               or lower(c.empresa) like lower(concat('%', :texto, '%')) or c.telefono like concat('%', :texto, '%')
            order by c.nombre""")
    List<Cliente> buscar(String texto);

    /** Suma o resta al saldo en una sola sentencia. Devuelve 0 si no alcanza. */
    @Modifying(flushAutomatically = true)
    @Query("update Cliente c set c.saldoFavor = c.saldoFavor + :valor where c.id = :id and c.saldoFavor + :valor >= 0")
    int cambiarSaldo(Long id, BigDecimal valor);
}
