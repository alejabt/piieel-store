package co.piieel.catalogo.controller;

import co.piieel.catalogo.dto.EnlaceRequest;
import co.piieel.catalogo.dto.EnlaceResponse;
import co.piieel.catalogo.service.EnlaceService;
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
@RequestMapping("/api/catalogo/enlaces")
@Tag(name = "Enlaces de campaña", description = "Enlaces cortos para TikTok e Instagram")
public class EnlaceController {

    private final EnlaceService servicio;

    public EnlaceController(EnlaceService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<EnlaceResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public EnlaceResponse buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnlaceResponse crear(@Valid @RequestBody EnlaceRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public EnlaceResponse actualizar(@PathVariable Long id, @Valid @RequestBody EnlaceRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
