package co.piieel.catalogo.controller;

import co.piieel.catalogo.service.AlmacenFotos;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/catalogo/imagenes")
@Tag(name = "Imágenes", description = "Sirve las fotos guardadas")
public class ImagenController {

    private final AlmacenFotos fotos;

    public ImagenController(AlmacenFotos fotos) {
        this.fotos = fotos;
    }

    @GetMapping("/{archivo}")
    public ResponseEntity<Resource> ver(@PathVariable String archivo) {
        Resource foto = fotos.cargar(archivo);
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(foto).orElse(MediaType.APPLICATION_OCTET_STREAM))
                // El nombre es único por foto, así que el navegador la puede guardar sin miedo a que cambie
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .body(foto);
    }
}
