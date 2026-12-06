package co.piieel.ventas.service;

import co.piieel.ventas.dto.CambioEstadoRequest;
import co.piieel.ventas.dto.PagoRequest;
import co.piieel.ventas.dto.PedidoActualizacionRequest;
import co.piieel.ventas.dto.PedidoCreadoResponse;
import co.piieel.ventas.dto.PedidoRequest;
import co.piieel.ventas.dto.PedidoResponse;
import co.piieel.ventas.dto.PedidoResumenResponse;
import co.piieel.ventas.entity.EstadoPedido;

import java.time.LocalDate;
import java.util.List;

public interface PedidoService {

    /** @param personal true si lo crea alguien de la tienda, que puede dar descuentos y cobrar bordado */
    PedidoCreadoResponse crear(PedidoRequest datos, boolean personal);

    /** Todos los filtros son opcionales; las dos fechas se incluyen. */
    List<PedidoResumenResponse> listar(EstadoPedido estado, LocalDate desde, LocalDate hasta);

    PedidoResponse buscar(Long id);

    PedidoResponse actualizar(Long id, PedidoActualizacionRequest datos);

    PedidoResponse cambiarEstado(Long id, CambioEstadoRequest datos);

    /** El primer abono separa el pedido (mínimo la mitad) y el que completa el total lo deja pagado. */
    PedidoResponse registrarPago(Long id, PagoRequest datos);

    /** Solo si no tiene pagos: si los tiene hay que cancelarlo, para no descuadrar la caja. */
    void eliminar(Long id);
}
