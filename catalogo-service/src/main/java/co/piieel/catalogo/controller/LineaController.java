package co.piieel.catalogo.controller;

import co.piieel.catalogo.dto.LineaRequest;
import co.piieel.catalogo.dto.LineaResponse;
import co.piieel.catalogo.service.LineaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo/lineas")
@Tag(name = "Líneas", description = "Esencial, Premium y Luz de Vida")
public class LineaController {

    private final LineaService servicio;

    public LineaController(LineaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<LineaResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public LineaResponse buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LineaResponse crear(@Valid @RequestBody LineaRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public LineaResponse actualizar(@PathVariable Long id, @Valid @RequestBody LineaRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
