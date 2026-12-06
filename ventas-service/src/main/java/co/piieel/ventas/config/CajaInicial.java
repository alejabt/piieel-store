package co.piieel.ventas.config;

import co.piieel.ventas.entity.CategoriaMovimiento;
import co.piieel.ventas.entity.MedioCaja;
import co.piieel.ventas.entity.MovimientoCaja;
import co.piieel.ventas.entity.TipoMovimiento;
import co.piieel.ventas.repository.MovimientoCajaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Abre la caja con 300.000 en efectivo la primera vez que arranca el servicio. */
@Component
public class CajaInicial implements CommandLineRunner {

    private static final BigDecimal BASE = BigDecimal.valueOf(300_000);

    private final MovimientoCajaRepository movimientos;

    public CajaInicial(MovimientoCajaRepository movimientos) {
        this.movimientos = movimientos;
    }

    @Override
    public void run(String... args) {
        if (movimientos.count() == 0) {
            movimientos.save(new MovimientoCaja(TipoMovimiento.BASE, CategoriaMovimiento.OTRO, MedioCaja.EFECTIVO,
                    "Base inicial de caja", BASE, LocalDateTime.now()));
        }
    }
}
