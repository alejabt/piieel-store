package co.piieel.catalogo.controller;

import co.piieel.catalogo.dto.AjusteStockRequest;
import co.piieel.catalogo.dto.ItemStockRequest;
import co.piieel.catalogo.dto.VarianteRequest;
import co.piieel.catalogo.dto.VarianteResponse;
import co.piieel.catalogo.service.VarianteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo/variantes")
@Tag(name = "Variantes", description = "Prendas concretas: talla, color, precio y stock")
public class VarianteController {

    private final VarianteService servicio;

    public VarianteController(VarianteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<VarianteResponse> listar(@RequestParam(required = false) Long productoId) {
        return servicio.listar(productoId);
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Variantes con stock menor o igual a su mínimo")
    public List<VarianteResponse> stockBajo() {
        return servicio.listarStockBajo();
    }

    @GetMapping("/{id}")
    public VarianteResponse buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @GetMapping("/{id}/encargo")
    @Operation(summary = "Cotiza la misma prenda en otra talla, para mandarla a hacer")
    public VarianteResponse cotizarEncargo(@PathVariable Long id, @RequestParam String talla) {
        return servicio.cotizarEncargo(id, talla);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VarianteResponse crear(@Valid @RequestBody VarianteRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public VarianteResponse actualizar(@PathVariable Long id, @Valid @RequestBody VarianteRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Suma o resta unidades", description = "cambio: 1 agrega una unidad, -1 la quita")
    public VarianteResponse ajustarStock(@PathVariable Long id, @Valid @RequestBody AjusteStockRequest datos) {
        return servicio.ajustarStock(id, datos.cambio());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @PostMapping("/reservar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Descuenta stock de un pedido (uso interno de ventas-service)",
            description = "Responde 409 si alguna prenda no alcanza, sin descontar ninguna")
    public void reservar(@RequestBody @NotEmpty(message = "La lista está vacía") List<@Valid ItemStockRequest> items) {
        servicio.reservar(items);
    }

    @PostMapping("/liberar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Devuelve stock de un pedido cancelado (uso interno de ventas-service)")
    public void liberar(@RequestBody @NotEmpty(message = "La lista está vacía") List<@Valid ItemStockRequest> items) {
        servicio.liberar(items);
    }
}
