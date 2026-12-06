package co.piieel.ventas.repository;

import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.entity.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Bloquea el pedido mientras se modifica, para que un doble clic no registre dos veces el mismo pago. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> buscarParaModificar(Long id);

    @EntityGraph(attributePaths = "cliente")
    @Query("""
            select p from Pedido p
            where (:estado is null or p.estado = :estado)
              and (:desde is null or p.fecha >= :desde) and (:hasta is null or p.fecha < :hasta)
            order by p.id desc""")
    List<Pedido> filtrar(EstadoPedido estado, LocalDateTime desde, LocalDateTime hasta);

    /** Un pedido se vende el día en que se termina de pagar, o sea, el de su último pago. */
    @Query("""
            select p from Pedido p
            where p.estado in :estados
              and (select max(g.fecha) from Pago g where g.pedido = p) >= :desde
              and (select max(g.fecha) from Pago g where g.pedido = p) < :hasta""")
    List<Pedido> vendidosEntre(Collection<EstadoPedido> estados, LocalDateTime desde, LocalDateTime hasta);

    @EntityGraph(attributePaths = "cliente")
    List<Pedido> findByEstadoAndFechaLimiteSeparadoLessThanEqualOrderByFechaLimiteSeparado(
            EstadoPedido estado, LocalDate limite);

    long countByEstado(EstadoPedido estado);
}
