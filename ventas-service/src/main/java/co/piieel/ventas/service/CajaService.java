package co.piieel.ventas.service;

import co.piieel.ventas.dto.MovimientoRequest;
import co.piieel.ventas.dto.MovimientoResponse;
import co.piieel.ventas.dto.ResumenCajaResponse;
import co.piieel.ventas.entity.Pago;

import java.time.YearMonth;
import java.util.List;

public interface CajaService {

    /** @param mes null para traer todos los movimientos */
    List<MovimientoResponse> listar(YearMonth mes);

    MovimientoResponse registrar(MovimientoRequest datos);

    /** Los que vienen del pago de un pedido no se pueden borrar. */
    void eliminar(Long id);

    /** @param mes null para el mes actual */
    ResumenCajaResponse resumen(YearMonth mes);

    /** Ingreso por venta. Pagar con saldo a favor no mueve la caja: ese dinero ya había entrado. */
    void registrarPago(Pago pago);
}
