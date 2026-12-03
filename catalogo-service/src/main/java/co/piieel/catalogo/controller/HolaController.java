package co.piieel.catalogo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint de prueba de la Fase 2: confirma que el servicio responde
 * a través del gateway. Se puede borrar cuando existan los CRUD reales.
 */
@RestController
@RequestMapping("/api/catalogo")
public class HolaController {

    @GetMapping("/hola")
    public Map<String, String> hola() {
        return Map.of("servicio", "catalogo-service", "estado", "funcionando");
    }
}
