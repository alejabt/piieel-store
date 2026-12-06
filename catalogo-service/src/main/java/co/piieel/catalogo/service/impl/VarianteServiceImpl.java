package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.dto.ItemStockRequest;
import co.piieel.catalogo.dto.VarianteRequest;
import co.piieel.catalogo.dto.VarianteResponse;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.entity.Talla;
import co.piieel.catalogo.entity.Variante;
import co.piieel.catalogo.exception.ConflictoException;
import co.piieel.catalogo.exception.DatosInvalidosException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.repository.TallaRepository;
import co.piieel.catalogo.repository.VarianteRepository;
import co.piieel.catalogo.service.VarianteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@Transactional
public class VarianteServiceImpl implements VarianteService {

    private static final Logger log = LoggerFactory.getLogger(VarianteServiceImpl.class);

    private final VarianteRepository variantes;
    private final ProductoRepository productos;
    private final TallaRepository tallas;

    public VarianteServiceImpl(VarianteRepository variantes, ProductoRepository productos, TallaRepository tallas) {
        this.variantes = variantes;
        this.productos = productos;
        this.tallas = tallas;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VarianteResponse> listar(Long productoId) {
        List<Variante> lista = productoId == null
                ? variantes.findAllByOrderById() : variantes.findByProductoIdOrderById(productoId);
        return lista.stream().map(VarianteResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VarianteResponse> listarStockBajo() {
        return variantes.buscarStockBajo().stream().map(VarianteResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VarianteResponse buscar(Long id) {
        return VarianteResponse.de(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public VarianteResponse cotizarEncargo(Long id, String talla) {
        Variante v = obtener(id);
        String[] partes = talla.trim().split("-");
        if (partes.length == 0 || partes.length > 2 || (partes.length == 2 && v.getPieza() != Pieza.CONJUNTO)) {
            throw new DatosInvalidosException("La talla " + talla + " no es válida para esta prenda");
        }
        String primera = nombreTalla(partes[0]);
        String segunda = partes.length == 2 ? nombreTalla(partes[1]) : primera;
        // Las tallas de saldo pueden tener precio rebajado: un encargo se cobra al precio pleno del color
        Variante referencia = variantes.findFirstByProductoIdAndColorAndTelaAndPiezaAndGeneroOrderByPrecioDesc(
                v.getProducto().getId(), v.getColor(), v.getTela(), v.getPieza(), v.getGenero()).orElse(v);
        return VarianteResponse.de(v)
                .porEncargo(primera.equals(segunda) ? primera : primera + "-" + segunda, referencia);
    }

    @Override
    public VarianteResponse crear(VarianteRequest datos) {
        return guardar(new Variante(), datos);
    }

    @Override
    public VarianteResponse actualizar(Long id, VarianteRequest datos) {
        return guardar(obtener(id), datos);
    }

    @Override
    public VarianteResponse ajustarStock(Long id, int cambio) {
        if (variantes.cambiarStock(id, cambio) == 0) {
            obtener(id); // si no existe, responde 404
            throw new ConflictoException("El stock no puede quedar en negativo");
        }
        return VarianteResponse.de(obtener(id));
    }

    @Override
    public void eliminar(Long id) {
        Variante variante = obtener(id);
        Long productoId = variante.getProducto().getId();
        variantes.delete(variante);
        variantes.flush();
        recalcularPrecioDesde(productoId);
    }

    @Override
    public void reservar(List<ItemStockRequest> items) {
        agrupar(items).forEach((id, cantidad) -> {
            if (variantes.cambiarStock(id, -cantidad) == 0) {
                Variante v = obtener(id);
                throw new ConflictoException("No hay stock suficiente de %s %s talla %s (quedan %d)"
                        .formatted(v.getProducto().getNombre(), v.getColor(), v.tallaTexto(), v.getStock()));
            }
        });
    }

    @Override
    public void liberar(List<ItemStockRequest> items) {
        agrupar(items).forEach((id, cantidad) -> {
            if (variantes.cambiarStock(id, cantidad) == 0) {
                // La prenda se borró del inventario: no debe impedir que se cancele el pedido
                log.warn("No se devolvieron {} unidades: la variante {} ya no existe", cantidad, id);
            }
        });
    }

    /** Suma las cantidades repetidas y ordena por id, para que dos reservas simultáneas no se bloqueen entre sí. */
    private static Map<Long, Integer> agrupar(List<ItemStockRequest> items) {
        Map<Long, Integer> cantidades = new TreeMap<>();
        items.forEach(item -> cantidades.merge(item.varianteId(), item.cantidad(), Integer::sum));
        return cantidades;
    }

    private VarianteResponse guardar(Variante v, VarianteRequest datos) {
        Producto producto = productos.findById(datos.productoId())
                .orElseThrow(() -> new DatosInvalidosException("No existe el producto con id " + datos.productoId()));
        Long productoAnterior = v.getProducto() == null ? null : v.getProducto().getId();

        v.setProducto(producto);
        asignarTallas(v, datos);
        v.setColor(datos.color().trim());
        v.setDescripcion(datos.descripcion());
        v.setPieza(datos.pieza());
        v.setTela(datos.tela());
        v.setGenero(datos.genero());
        v.setPrecio(datos.precio());
        v.setAplicaDescuento(datos.aplicaDescuento() == null || datos.aplicaDescuento());
        v.setCosto(datos.costo());
        v.setOrigen(datos.origen());
        v.setStock(datos.stock());
        v.setStockMinimo(datos.stockMinimo());
        variantes.saveAndFlush(v);

        recalcularPrecioDesde(producto.getId());
        if (productoAnterior != null && !productoAnterior.equals(producto.getId())) {
            recalcularPrecioDesde(productoAnterior);
        }
        return VarianteResponse.de(v);
    }

    private void asignarTallas(Variante v, VarianteRequest datos) {
        Long blusa = datos.pieza() == Pieza.PANTALON ? null : datos.tallaBlusaId();
        Long pantalon = datos.pieza() == Pieza.BLUSA ? null : datos.tallaPantalonId();
        if (datos.pieza() == Pieza.CONJUNTO) {
            blusa = blusa == null ? pantalon : blusa;
            pantalon = pantalon == null ? blusa : pantalon;
        }
        if (blusa == null && pantalon == null) {
            throw new DatosInvalidosException("Falta la talla de la prenda");
        }
        v.setTallaBlusa(talla(blusa));
        v.setTallaPantalon(talla(pantalon));
    }

    private Talla talla(Long id) {
        return id == null ? null : tallas.findById(id)
                .orElseThrow(() -> new DatosInvalidosException("No existe la talla con id " + id));
    }

    private String nombreTalla(String nombre) {
        return tallas.findByNombreIgnoreCase(nombre).map(Talla::getNombre)
                .orElseThrow(() -> new DatosInvalidosException("No existe la talla " + nombre));
    }

    /** El "desde" se calcula sobre los conjuntos; una blusa suelta solo cuenta si no hay conjuntos. */
    private void recalcularPrecioDesde(Long productoId) {
        BigDecimal minimo = variantes.precioMinimo(productoId, Pieza.CONJUNTO);
        if (minimo == null) {
            minimo = variantes.precioMinimo(productoId);
        }
        if (minimo != null) {
            productos.getReferenceById(productoId).setPrecioDesde(minimo);
        }
    }

    private Variante obtener(Long id) {
        return variantes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la variante con id " + id));
    }
}
