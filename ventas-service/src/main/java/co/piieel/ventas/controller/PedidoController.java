package co.piieel.ventas.controller;

import co.piieel.ventas.dto.CambioEstadoRequest;
import co.piieel.ventas.dto.PagoRequest;
import co.piieel.ventas.dto.PedidoActualizacionRequest;
import co.piieel.ventas.dto.PedidoCreadoResponse;
import co.piieel.ventas.dto.PedidoRequest;
import co.piieel.ventas.dto.PedidoResponse;
import co.piieel.ventas.dto.PedidoResumenResponse;
import co.piieel.ventas.entity.EstadoPedido;
import co.piieel.ventas.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ventas/pedidos")
@Tag(name = "Pedidos", description = "Desde que se piden hasta que se entregan")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un pedido (público)",
            description = "Toma los precios del catálogo. Si falta stock, el pedido queda como ENCARGO. "
                    + "Devuelve el código y el enlace de WhatsApp con el resumen")
    public PedidoCreadoResponse crear(
            @Valid @RequestBody PedidoRequest datos,
            // La pone el gateway después de validar el token; las clientas de la tienda no la tienen
            @Parameter(hidden = true) @RequestHeader(name = "X-Usuario-Rol", required = false) String rol) {
        return servicio.crear(datos, rol != null);
    }

    @GetMapping
    public List<PedidoResumenResponse> listar(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(estado, desde, hasta);
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corrige descuento, bordado, fecha de entrega, guía y dirección")
    public PedidoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PedidoActualizacionRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambia el estado", description = "Al cancelar, devuelve el stock y deja lo abonado como saldo a favor")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest datos) {
        return servicio.cambiarEstado(id, datos);
    }

    @PostMapping("/{id}/pagos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un pago",
            description = "El primero debe ser de al menos la mitad y separa el pedido; al completar el total queda PAGADO")
    public PedidoResponse registrarPago(@PathVariable Long id, @Valid @RequestBody PagoRequest datos) {
        return servicio.registrarPago(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un pedido sin pagos")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
