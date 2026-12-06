package co.piieel.ventas.controller;

import co.piieel.ventas.dto.PanelResponse;
import co.piieel.ventas.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ventas/reportes")
@Tag(name = "Reportes")
public class ReporteController {

    private final ReporteService servicio;

    public ReporteController(ReporteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/panel")
    @Operation(summary = "Cifras de la pantalla de inicio del panel")
    public PanelResponse panel() {
        return servicio.panel();
    }
}
