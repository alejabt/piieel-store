package co.piieel.ventas.repository;

import co.piieel.ventas.entity.MedioCaja;
import co.piieel.ventas.entity.MovimientoCaja;
import co.piieel.ventas.entity.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    List<MovimientoCaja> findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaDescIdDesc(
            LocalDateTime desde, LocalDateTime hasta);

    List<MovimientoCaja> findAllByOrderByFechaDescIdDesc();

    /** Todo lo que ha entrado menos todo lo que ha salido por ese medio. */
    @Query("""
            select coalesce(sum(case when m.tipo = co.piieel.ventas.entity.TipoMovimiento.EGRESO
                                     then -m.valor else m.valor end), 0)
            from MovimientoCaja m where m.medio = :medio""")
    BigDecimal saldo(MedioCaja medio);

    @Query("""
            select coalesce(sum(m.valor), 0) from MovimientoCaja m
            where m.tipo = :tipo and m.fecha >= :desde and m.fecha < :hasta""")
    BigDecimal total(TipoMovimiento tipo, LocalDateTime desde, LocalDateTime hasta);
}
