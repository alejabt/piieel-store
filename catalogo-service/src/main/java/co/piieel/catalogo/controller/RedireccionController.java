package co.piieel.catalogo.controller;

import co.piieel.catalogo.service.EnlaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Dirección corta que se pega en las publicaciones: /r/{codigo}. */
@RestController
@Tag(name = "Enlaces de campaña")
public class RedireccionController {

    private final EnlaceService servicio;

    public RedireccionController(EnlaceService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/r/{codigo}")
    @Operation(summary = "Suma un clic y redirige a la ficha del producto o a WhatsApp")
    public ResponseEntity<Void> redirigir(@PathVariable String codigo) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(servicio.resolver(codigo))
                .cacheControl(CacheControl.noStore()) // si el navegador la guarda, no se contarían los clics
                .build();
    }
}
