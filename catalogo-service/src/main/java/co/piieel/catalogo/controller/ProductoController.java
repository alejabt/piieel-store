package co.piieel.catalogo.controller;

import co.piieel.catalogo.dto.ImagenResponse;
import co.piieel.catalogo.dto.ProductoDetalleResponse;
import co.piieel.catalogo.dto.ProductoRequest;
import co.piieel.catalogo.dto.ProductoResponse;
import co.piieel.catalogo.service.ImagenService;
import co.piieel.catalogo.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo/productos")
@Tag(name = "Productos", description = "Modelos de uniforme y sus fotos")
public class ProductoController {

    /** La pone el gateway después de validar el token. Sin ella, quien consulta es una clienta de la tienda. */
    private static final String ROL = "X-Usuario-Rol";

    private final ProductoService servicio;
    private final ImagenService imagenes;

    public ProductoController(ProductoService servicio, ImagenService imagenes) {
        this.servicio = servicio;
        this.imagenes = imagenes;
    }

    @GetMapping
    @Operation(summary = "Catálogo con filtros opcionales")
    public List<ProductoResponse> listar(
            @Parameter(description = "Nombre de la línea, p. ej. Premium") @RequestParam(required = false) String linea,
            @Parameter(description = "Talla con prendas disponibles, p. ej. M") @RequestParam(required = false) String talla,
            @Parameter(description = "true = solo productos en descuento") @RequestParam(required = false) Boolean descuento,
            @Parameter(description = "nombre, precio_asc, precio_desc o recientes") @RequestParam(required = false) String orden,
            @Parameter(description = "Muestra también los inactivos (solo personal)")
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @Parameter(hidden = true) @RequestHeader(name = ROL, required = false) String rol) {
        return servicio.listar(linea, talla, descuento, orden, incluirInactivos && rol != null);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ficha del producto con variantes y fotos agrupadas por color")
    public ProductoDetalleResponse buscar(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(name = ROL, required = false) String rol) {
        return servicio.buscar(id, rol != null);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina el producto", description = "Si ya tiene variantes solo lo desactiva")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @PostMapping(path = "/{id}/imagenes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Sube una foto (JPG, PNG o WebP)", description = "Sin color, queda como foto general del modelo")
    public ImagenResponse subirImagen(@PathVariable Long id, @RequestPart MultipartFile archivo,
                                      @RequestParam(required = false) String color) {
        return imagenes.agregar(id, archivo, color);
    }

    @DeleteMapping("/{id}/imagenes/{imagenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarImagen(@PathVariable Long id, @PathVariable Long imagenId) {
        imagenes.eliminar(id, imagenId);
    }
}
