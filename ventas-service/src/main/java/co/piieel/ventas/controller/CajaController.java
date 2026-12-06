package co.piieel.ventas.controller;

import co.piieel.ventas.dto.MovimientoRequest;
import co.piieel.ventas.dto.MovimientoResponse;
import co.piieel.ventas.dto.ResumenCajaResponse;
import co.piieel.ventas.service.CajaService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/ventas/caja")
@Tag(name = "Caja", description = "Dinero que entra y sale, en efectivo y Bancolombia")
public class CajaController {

    private final CajaService servicio;

    public CajaController(CajaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/movimientos")
    public List<MovimientoResponse> listar(
            @Parameter(description = "Mes en formato 2026-01; vacío para todos",
                    schema = @Schema(type = "string"))
            @RequestParam(required = false) YearMonth mes) {
        return servicio.listar(mes);
    }

    @PostMapping("/movimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse registrar(@Valid @RequestBody MovimientoRequest datos) {
        return servicio.registrar(datos);
    }

    @DeleteMapping("/movimientos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @GetMapping("/resumen")
    public ResumenCajaResponse resumen(
            @Parameter(description = "Mes en formato 2026-01; vacío para el actual",
                    schema = @Schema(type = "string"))
            @RequestParam(required = false) YearMonth mes) {
        return servicio.resumen(mes);
    }
}
