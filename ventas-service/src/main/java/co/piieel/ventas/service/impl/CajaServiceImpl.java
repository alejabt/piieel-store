package co.piieel.ventas.service.impl;

import co.piieel.ventas.dto.MovimientoRequest;
import co.piieel.ventas.dto.MovimientoResponse;
import co.piieel.ventas.dto.ResumenCajaResponse;
import co.piieel.ventas.entity.CategoriaMovimiento;
import co.piieel.ventas.entity.MedioCaja;
import co.piieel.ventas.entity.MedioPago;
import co.piieel.ventas.entity.MovimientoCaja;
import co.piieel.ventas.entity.Pago;
import co.piieel.ventas.entity.TipoMovimiento;
import co.piieel.ventas.exception.ConflictoException;
import co.piieel.ventas.exception.RecursoNoEncontradoException;
import co.piieel.ventas.repository.MovimientoCajaRepository;
import co.piieel.ventas.service.CajaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional
public class CajaServiceImpl implements CajaService {

    private final MovimientoCajaRepository movimientos;

    public CajaServiceImpl(MovimientoCajaRepository movimientos) {
        this.movimientos = movimientos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(YearMonth mes) {
        List<MovimientoCaja> lista = mes == null
                ? movimientos.findAllByOrderByFechaDescIdDesc()
                : movimientos.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaDescIdDesc(inicio(mes), fin(mes));
        return lista.stream().map(MovimientoResponse::de).toList();
    }

    @Override
    public MovimientoResponse registrar(MovimientoRequest datos) {
        LocalDate hoy = LocalDate.now();
        LocalDate dia = datos.fecha() == null ? hoy : datos.fecha();
        LocalDateTime fecha = dia.equals(hoy) ? LocalDateTime.now() : dia.atTime(LocalTime.NOON);
        return MovimientoResponse.de(movimientos.save(new MovimientoCaja(datos.tipo(), datos.categoria(),
                datos.medio(), datos.concepto().trim(), datos.valor(), fecha)));
    }

    @Override
    public void eliminar(Long id) {
        MovimientoCaja movimiento = movimientos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el movimiento con id " + id));
        if (movimiento.getPago() != null) {
            throw new ConflictoException("Este ingreso viene del pago de un pedido y no se puede borrar");
        }
        movimientos.delete(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenCajaResponse resumen(YearMonth mes) {
        YearMonth consultado = mes == null ? YearMonth.now() : mes;
        BigDecimal efectivo = movimientos.saldo(MedioCaja.EFECTIVO);
        BigDecimal bancolombia = movimientos.saldo(MedioCaja.BANCOLOMBIA);
        return new ResumenCajaResponse(consultado, efectivo.add(bancolombia), efectivo, bancolombia,
                movimientos.total(TipoMovimiento.INGRESO, inicio(consultado), fin(consultado)),
                movimientos.total(TipoMovimiento.EGRESO, inicio(consultado), fin(consultado)));
    }

    @Override
    public void registrarPago(Pago pago) {
        if (pago.getMedio() == MedioPago.SALDO_FAVOR) {
            return;
        }
        MovimientoCaja ingreso = new MovimientoCaja(TipoMovimiento.INGRESO, CategoriaMovimiento.VENTA,
                MedioCaja.valueOf(pago.getMedio().name()), "Pago del pedido " + pago.getPedido().getCodigo(),
                pago.getValor(), pago.getFecha());
        ingreso.setPago(pago);
        movimientos.save(ingreso);
    }

    private static LocalDateTime inicio(YearMonth mes) {
        return mes.atDay(1).atStartOfDay();
    }

    private static LocalDateTime fin(YearMonth mes) {
        return inicio(mes.plusMonths(1));
    }
}
