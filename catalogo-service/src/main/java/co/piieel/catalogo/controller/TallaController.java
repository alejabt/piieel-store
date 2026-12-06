package co.piieel.catalogo.controller;

import co.piieel.catalogo.dto.TallaRequest;
import co.piieel.catalogo.dto.TallaResponse;
import co.piieel.catalogo.service.TallaService;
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
@RequestMapping("/api/catalogo/tallas")
@Tag(name = "Tallas", description = "XXS a XXL")
public class TallaController {

    private final TallaService servicio;

    public TallaController(TallaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<TallaResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public TallaResponse buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TallaResponse crear(@Valid @RequestBody TallaRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public TallaResponse actualizar(@PathVariable Long id, @Valid @RequestBody TallaRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
