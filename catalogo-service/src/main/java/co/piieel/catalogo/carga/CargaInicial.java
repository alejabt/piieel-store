package co.piieel.catalogo.carga;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.ImagenProducto;
import co.piieel.catalogo.entity.Linea;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.entity.Talla;
import co.piieel.catalogo.entity.Tela;
import co.piieel.catalogo.entity.Variante;
import co.piieel.catalogo.repository.ImagenProductoRepository;
import co.piieel.catalogo.repository.LineaRepository;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.repository.TallaRepository;
import co.piieel.catalogo.repository.VarianteRepository;
import co.piieel.catalogo.service.AlmacenFotos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Llena las tablas la primera vez que arranca el servicio. Si ya tienen datos, no hace nada.
 * Los datos salen del inventario y del catálogo 2026 de PiiEEL, pasados a tres archivos:
 * productos.csv (modelos), inventario.csv (prendas) y fotos.csv (fotos por color).
 */
@Component
public class CargaInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private static final List<String> TALLAS = List.of("XXS", "XS", "S", "M", "L", "XL", "XXL");

    private final LineaRepository lineas;
    private final TallaRepository tallas;
    private final ProductoRepository productos;
    private final VarianteRepository variantes;
    private final ImagenProductoRepository imagenes;
    private final AlmacenFotos almacen;
    private final Path carpeta;

    public CargaInicial(LineaRepository lineas, TallaRepository tallas, ProductoRepository productos,
                        VarianteRepository variantes, ImagenProductoRepository imagenes, AlmacenFotos almacen,
                        @Value("${piieel.datos.carpeta}") String carpeta) {
        this.lineas = lineas;
        this.tallas = tallas;
        this.productos = productos;
        this.variantes = variantes;
        this.imagenes = imagenes;
        this.almacen = almacen;
        this.carpeta = Path.of(carpeta);
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (lineas.count() == 0) {
            lineas.saveAll(List.of(
                    new Linea("Esencial", "Uniformes a color para el día a día"),
                    new Linea("Premium", "Elegancia y comodidad con materiales de alto nivel, para profesionales exigentes"),
                    new Linea("Luz de Vida", "Uniformes blancos, inspirados en la esperanza que da la enfermería")));
        }
        if (tallas.count() == 0) {
            for (int i = 0; i < TALLAS.size(); i++) {
                tallas.save(new Talla(TALLAS.get(i), i + 1));
            }
        }
        if (productos.count() == 0) {
            cargarCatalogo();
        }
    }

    private void cargarCatalogo() throws IOException {
        if (!Files.isReadable(carpeta.resolve("inventario.csv"))) {
            log.warn("No se encontró el inventario inicial en {}: el catálogo arranca vacío", carpeta.toAbsolutePath());
            return;
        }
        Map<String, Producto> creados = cargarProductos();
        int prendas = cargarPrendas(creados);
        int fotos = cargarFotos(creados);
        log.info("Catálogo inicial cargado: {} productos, {} variantes y {} fotos", creados.size(), prendas, fotos);
    }

    private Map<String, Producto> cargarProductos() throws IOException {
        Map<String, Linea> lineaPorNombre = lineas.findAll().stream()
                .collect(Collectors.toMap(Linea::getNombre, Function.identity()));
        Map<String, Producto> creados = new HashMap<>();
        for (Map<String, String> fila : LectorCsv.leer(carpeta.resolve("productos.csv"))) {
            Producto producto = new Producto();
            producto.setNombre(fila.get("estilo"));
            producto.setDescripcion(textoONulo(fila.get("descripcion")));
            producto.setLinea(lineaPorNombre.get(fila.get("linea")));
            producto.setDescuentoPct(Integer.parseInt(fila.get("descuento")));
            creados.put(clave(fila), productos.save(producto));
        }
        return creados;
    }

    private int cargarPrendas(Map<String, Producto> creados) throws IOException {
        Map<String, Talla> tallaPorNombre = tallas.findAll().stream()
                .collect(Collectors.toMap(Talla::getNombre, Function.identity()));
        List<Map<String, String>> filas = LectorCsv.leer(carpeta.resolve("inventario.csv"));
        for (Map<String, String> fila : filas) {
            Variante variante = crearVariante(fila, creados.get(clave(fila)), tallaPorNombre);
            actualizarPrecioDesde(variante);
            variantes.save(variante);
        }
        return filas.size();
    }

    private int cargarFotos(Map<String, Producto> creados) throws IOException {
        List<Map<String, String>> filas = LectorCsv.leer(carpeta.resolve("fotos.csv"));
        int orden = 0;
        for (Map<String, String> fila : filas) {
            ImagenProducto imagen = new ImagenProducto();
            imagen.setProducto(creados.get(clave(fila)));
            imagen.setColor(fila.get("color"));
            imagen.setOrden(++orden);
            imagen.setArchivo(almacen.importar(carpeta.resolve("fotos").resolve(fila.get("archivo"))));
            imagenes.save(imagen);
        }
        return filas.size();
    }

    static Variante crearVariante(Map<String, String> fila, Producto producto, Map<String, Talla> tallas) {
        Pieza pieza = Pieza.valueOf(fila.get("pieza"));
        String[] partes = fila.get("talla").split("-"); // "S-M" = blusa S, pantalón M
        Variante variante = new Variante();
        variante.setProducto(producto);
        variante.setTallaBlusa(tallas.get(partes[0]));
        variante.setTallaPantalon(pieza == Pieza.BLUSA ? null : tallas.get(partes[partes.length - 1]));
        variante.setColor(fila.get("color"));
        variante.setDescripcion(textoONulo(fila.get("descripcion")));
        variante.setPieza(pieza);
        variante.setTela(Tela.valueOf(fila.get("tela")));
        variante.setGenero(Genero.valueOf(fila.get("genero")));
        variante.setPrecio(new BigDecimal(fila.get("precio")));
        variante.setAplicaDescuento(fila.get("con_descuento").equals("si"));
        variante.setCosto(fila.get("costo").isEmpty() ? null : new BigDecimal(fila.get("costo")));
        variante.setOrigen(Origen.valueOf(fila.get("origen")));
        variante.setStock(Integer.parseInt(fila.get("unidades")));
        variante.setStockMinimo(1);
        return variante;
    }

    private static void actualizarPrecioDesde(Variante variante) {
        Producto producto = variante.getProducto();
        BigDecimal actual = producto.getPrecioDesde();
        if (variante.getPieza() == Pieza.CONJUNTO
                && (actual.signum() == 0 || variante.getPrecio().compareTo(actual) < 0)) {
            producto.setPrecioDesde(variante.getPrecio());
        }
    }

    /** Un mismo estilo puede existir en color y en blanco: son productos distintos, de líneas distintas. */
    private static String clave(Map<String, String> fila) {
        return fila.get("linea") + "|" + fila.get("estilo");
    }

    private static String textoONulo(String texto) {
        return texto.isEmpty() ? null : texto;
    }
}
