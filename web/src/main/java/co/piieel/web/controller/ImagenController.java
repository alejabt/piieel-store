package co.piieel.web.controller;

import co.piieel.web.api.ApiException;
import co.piieel.web.api.TiendaApi;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.Duration;

/** El navegador pide las fotos aquí y la web las trae del gateway, que puede no ser visible desde internet. */
@Controller
public class ImagenController {

    private final TiendaApi api;

    public ImagenController(TiendaApi api) {
        this.api = api;
    }

    @GetMapping("/imagenes/{archivo}")
    public ResponseEntity<byte[]> ver(@PathVariable String archivo) {
        try {
            ResponseEntity<byte[]> foto = api.imagen(archivo);
            return ResponseEntity.ok()
                    .contentType(foto.getHeaders().getContentType())
                    .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                    .body(foto.getBody());
        } catch (ApiException e) {
            return ResponseEntity.status(e.getEstado()).build();
        }
    }
}
