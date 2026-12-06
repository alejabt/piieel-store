package co.piieel.catalogo.carga;

import co.piieel.catalogo.entity.Linea;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.entity.Talla;
import co.piieel.catalogo.entity.Variante;
import co.piieel.catalogo.repository.LineaRepository;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.repository.TallaRepository;
import co.piieel.catalogo.repository.VarianteRepository;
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

/** Llena las tablas la primera vez que arranca el servicio. Si ya tienen datos, no hace nada. */
@Component
public class CargaInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private static final List<String> TALLAS = List.of("XXS", "XS", "S", "M", "L", "XL", "XXL");

    private final LineaRepository lineas;
    private final TallaRepository tallas;
    private final ProductoRepository productos;
    private final VarianteRepository variantes;
    private final Path archivo;

    public CargaInicial(LineaRepository lineas, TallaRepository tallas, ProductoRepository productos,
                        VarianteRepository variantes, @Value("${piieel.inventario.archivo}") String archivo) {
        this.lineas = lineas;
        this.tallas = tallas;
        this.productos = productos;
        this.variantes = variantes;
        this.archivo = Path.of(archivo);
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (lineas.count() == 0) {
            lineas.saveAll(List.of(
                    new Linea(LectorInventario.ESENCIAL, "Uniformes a color para el día a día"),
                    new Linea(LectorInventario.PREMIUM, "Diseños exclusivos en tela premium"),
                    new Linea(LectorInventario.LUZ_DE_VIDA, "Uniformes blancos")));
        }
        if (tallas.count() == 0) {
            for (int i = 0; i < TALLAS.size(); i++) {
                tallas.save(new Talla(TALLAS.get(i), i + 1));
            }
        }
        if (productos.count() == 0) {
            cargarInventario();
        }
    }

    private void cargarInventario() throws IOException {
        if (!Files.isReadable(archivo)) {
            log.warn("No se encontró el inventario inicial en {}: el catálogo arranca vacío", archivo.toAbsolutePath());
            return;
        }
        Map<String, Linea> lineaPorNombre = lineas.findAll().stream()
                .collect(Collectors.toMap(Linea::getNombre, Function.identity()));
        Map<String, Talla> tallaPorNombre = tallas.findAll().stream()
                .collect(Collectors.toMap(Talla::getNombre, Function.identity()));
        Map<String, Producto> creados = new HashMap<>();

        List<FilaInventario> filas = LectorInventario.leer(Files.readAllLines(archivo));
        for (FilaInventario fila : filas) {
            // Un mismo estilo puede existir en color y en blanco: son productos distintos, de líneas distintas
            Producto producto = creados.computeIfAbsent(fila.producto() + "|" + fila.linea(),
                    clave -> crearProducto(fila, lineaPorNombre.get(fila.linea())));
            actualizarPrecioDesde(producto, fila);
            variantes.save(crearVariante(fila, producto, tallaPorNombre));
        }
        log.info("Inventario inicial cargado: {} productos y {} variantes", creados.size(), filas.size());
    }

    private Producto crearProducto(FilaInventario fila, Linea linea) {
        Producto producto = new Producto();
        producto.setNombre(fila.producto());
        producto.setLinea(linea);
        // Los estilos que aún no tienen nombre no se publican en la tienda
        producto.setActivo(!fila.producto().startsWith("Sin nombre"));
        return productos.save(producto);
    }

    private static void actualizarPrecioDesde(Producto producto, FilaInventario fila) {
        BigDecimal actual = producto.getPrecioDesde();
        if (fila.pieza() == Pieza.CONJUNTO && (actual.signum() == 0 || fila.precio().compareTo(actual) < 0)) {
            producto.setPrecioDesde(fila.precio());
        }
    }

    private static Variante crearVariante(FilaInventario fila, Producto producto, Map<String, Talla> tallas) {
        Variante variante = new Variante();
        variante.setProducto(producto);
        variante.setTallaBlusa(tallas.get(fila.tallaBlusa()));
        variante.setTallaPantalon(fila.tallaPantalon() == null ? null : tallas.get(fila.tallaPantalon()));
        variante.setColor(fila.color());
        variante.setDescripcion(fila.descripcion());
        variante.setPieza(fila.pieza());
        variante.setTela(fila.tela());
        variante.setGenero(fila.genero());
        variante.setPrecio(fila.precio());
        variante.setOrigen(fila.origen());
        variante.setStock(fila.stock());
        variante.setStockMinimo(1);
        return variante;
    }
}
