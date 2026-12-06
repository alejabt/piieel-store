package co.piieel.ventas.catalogo;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Llama a catalogo-service directamente: Feign averigua en Eureka dónde está, sin pasar por el gateway. */
@FeignClient(name = "catalogo-service", path = "/api/catalogo/variantes")
public interface CatalogoClient {

    @GetMapping("/{id}")
    VarianteCatalogo variante(@PathVariable Long id);

    @GetMapping("/{id}/encargo")
    VarianteCatalogo encargo(@PathVariable Long id, @RequestParam String talla);

    @GetMapping("/stock-bajo")
    List<VarianteCatalogo> stockBajo();

    @PostMapping("/reservar")
    void reservar(@RequestBody List<ItemStock> items);

    @PostMapping("/liberar")
    void liberar(@RequestBody List<ItemStock> items);
}
