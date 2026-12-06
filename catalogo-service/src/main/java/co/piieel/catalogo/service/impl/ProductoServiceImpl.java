package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.dto.ColorResponse;
import co.piieel.catalogo.dto.ImagenResponse;
import co.piieel.catalogo.dto.LineaResponse;
import co.piieel.catalogo.dto.ProductoDetalleResponse;
import co.piieel.catalogo.dto.ProductoRequest;
import co.piieel.catalogo.dto.ProductoResponse;
import co.piieel.catalogo.dto.VarianteTiendaResponse;
import co.piieel.catalogo.entity.ImagenProducto;
import co.piieel.catalogo.entity.Linea;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.entity.Talla;
import co.piieel.catalogo.entity.Variante;
import co.piieel.catalogo.exception.DatosInvalidosException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.repository.LineaRepository;
import co.piieel.catalogo.repository.ProductoFiltros;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.repository.VarianteRepository;
import co.piieel.catalogo.service.AlmacenFotos;
import co.piieel.catalogo.service.Precios;
import co.piieel.catalogo.service.ProductoService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productos;
    private final LineaRepository lineas;
    private final VarianteRepository variantes;
    private final AlmacenFotos fotos;

    public ProductoServiceImpl(ProductoRepository productos, LineaRepository lineas, VarianteRepository variantes,
                               AlmacenFotos fotos) {
        this.productos = productos;
        this.lineas = lineas;
        this.variantes = variantes;
        this.fotos = fotos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String linea, String talla, Boolean descuento, String orden,
                                         boolean incluirInactivos) {
        List<Specification<Producto>> filtros = new ArrayList<>();
        if (!incluirInactivos) {
            filtros.add(ProductoFiltros.activo());
        }
        if (tieneTexto(linea)) {
            filtros.add(ProductoFiltros.deLinea(linea.trim()));
        }
        if (tieneTexto(talla)) {
            filtros.add(ProductoFiltros.conTallaDisponible(talla.trim()));
        }
        if (Boolean.TRUE.equals(descuento)) {
            filtros.add(ProductoFiltros.conDescuento());
        }
        return productos.findAll(Specification.allOf(filtros), ordenar(orden)).stream().map(this::resumir).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDetalleResponse buscar(Long id, boolean incluirInactivos) {
        Producto producto = obtener(id);
        if (!producto.isActivo() && !incluirInactivos) {
            throw noExiste(id);
        }
        return detallar(producto);
    }

    @Override
    public ProductoResponse crear(ProductoRequest datos) {
        return guardar(new Producto(), datos);
    }

    @Override
    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        return guardar(obtener(id), datos);
    }

    @Override
    public void eliminar(Long id) {
        Producto producto = obtener(id);
        if (variantes.existsByProductoId(id)) {
            producto.setActivo(false);
            return;
        }
        List<String> archivos = producto.getImagenes().stream().map(ImagenProducto::getArchivo).toList();
        productos.delete(producto);
        productos.flush();
        archivos.forEach(fotos::eliminar);
    }

    private ProductoResponse guardar(Producto producto, ProductoRequest datos) {
        Linea linea = lineas.findById(datos.lineaId())
                .orElseThrow(() -> new DatosInvalidosException("No existe la línea con id " + datos.lineaId()));
        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(datos.descripcion());
        producto.setDescuentoPct(datos.descuentoPct() == null ? 0 : datos.descuentoPct());
        producto.setActivo(datos.activo() == null || datos.activo());
        producto.setLinea(linea);
        if (producto.getVariantes().isEmpty() && datos.precioDesde() != null) {
            producto.setPrecioDesde(datos.precioDesde());
        }
        return resumir(productos.save(producto));
    }

    private Producto obtener(Long id) {
        return productos.findById(id).orElseThrow(() -> noExiste(id));
    }

    private static RecursoNoEncontradoException noExiste(Long id) {
        return new RecursoNoEncontradoException("No existe el producto con id " + id);
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private static Sort ordenar(String orden) {
        return switch (orden == null || orden.isBlank() ? "nombre" : orden) {
            case "nombre" -> Sort.by("nombre", "id");
            case "precio_asc" -> Sort.by("precioDesde", "nombre");
            case "precio_desc" -> Sort.by(Sort.Order.desc("precioDesde"), Sort.Order.asc("nombre"));
            case "recientes" -> Sort.by(Sort.Order.desc("id"));
            default -> throw new DatosInvalidosException(
                    "El orden debe ser nombre, precio_asc, precio_desc o recientes");
        };
    }

    private ProductoResponse resumir(Producto p) {
        List<Variante> disponibles = p.getVariantes().stream().filter(v -> v.getStock() > 0).toList();
        List<String> tallas = disponibles.stream()
                .flatMap(v -> Stream.of(v.getTallaBlusa(), v.getTallaPantalon()).filter(Objects::nonNull))
                .sorted(Comparator.comparing(Talla::getOrden))
                .map(Talla::getNombre).distinct().toList();
        PrecioDesde desde = precioDesde(p);
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), desde.precio(),
                p.getDescuentoPct(), desde.conDescuento(), p.isActivo(),
                LineaResponse.de(p.getLinea()),
                p.getImagenes().isEmpty() ? null : p.getImagenes().getFirst().getArchivo(),
                colores(p),
                tallas,
                disponibles.stream().mapToInt(Variante::getStock).sum());
    }

    private ProductoDetalleResponse detallar(Producto p) {
        Map<String, List<VarianteTiendaResponse>> variantesPorColor = new LinkedHashMap<>();
        Map<String, List<ImagenResponse>> imagenesPorColor = new LinkedHashMap<>();
        List<ImagenResponse> generales = new ArrayList<>();

        p.getVariantes().stream()
                .sorted(Comparator.comparing(ProductoServiceImpl::ordenTalla))
                .forEach(v -> variantesPorColor.computeIfAbsent(v.getColor(), c -> new ArrayList<>())
                        .add(VarianteTiendaResponse.de(v)));

        for (ImagenProducto imagen : p.getImagenes()) {
            // Una foto de un color que ya no tiene prendas se muestra como foto general
            variantesPorColor.keySet().stream()
                    .filter(color -> color.equalsIgnoreCase(imagen.getColor()))
                    .findFirst()
                    .map(color -> imagenesPorColor.computeIfAbsent(color, c -> new ArrayList<>()))
                    .orElse(generales)
                    .add(ImagenResponse.de(imagen));
        }

        List<ColorResponse> colores = colores(p).stream()
                .map(color -> new ColorResponse(color,
                        imagenesPorColor.getOrDefault(color, List.of()), variantesPorColor.get(color)))
                .toList();
        PrecioDesde desde = precioDesde(p);
        return new ProductoDetalleResponse(p.getId(), p.getNombre(), p.getDescripcion(), desde.precio(),
                p.getDescuentoPct(), desde.conDescuento(), p.isActivo(),
                LineaResponse.de(p.getLinea()), colores, generales);
    }

    /** Los colores que tienen prendas. Primero los que tienen foto, en el orden de las fotos. */
    private static List<String> colores(Producto p) {
        List<String> conPrendas = p.getVariantes().stream().map(Variante::getColor).distinct().toList();
        Stream<String> conFoto = p.getImagenes().stream().flatMap(imagen -> conPrendas.stream()
                .filter(color -> color.equalsIgnoreCase(imagen.getColor())));
        return Stream.concat(conFoto, conPrendas.stream()).distinct().toList();
    }

    private record PrecioDesde(BigDecimal precio, BigDecimal conDescuento) {
    }

    /** El del conjunto que termina saliendo más barato, porque no todas las prendas llevan el descuento. */
    private static PrecioDesde precioDesde(Producto p) {
        boolean hayConjuntos = p.getVariantes().stream().anyMatch(v -> v.getPieza() == Pieza.CONJUNTO);
        return p.getVariantes().stream()
                .filter(v -> !hayConjuntos || v.getPieza() == Pieza.CONJUNTO)
                .min(Comparator.comparing(Variante::precioFinal))
                .map(v -> new PrecioDesde(v.getPrecio(), v.precioFinal()))
                .orElseGet(() -> new PrecioDesde(p.getPrecioDesde(),
                        Precios.conDescuento(p.getPrecioDesde(), p.getDescuentoPct())));
    }

    private static int ordenTalla(Variante v) {
        Talla talla = v.getTallaBlusa() != null ? v.getTallaBlusa() : v.getTallaPantalon();
        return talla == null ? 0 : talla.getOrden();
    }
}
