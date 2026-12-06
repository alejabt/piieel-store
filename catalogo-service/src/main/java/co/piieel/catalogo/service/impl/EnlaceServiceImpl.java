package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.dto.EnlaceRequest;
import co.piieel.catalogo.dto.EnlaceResponse;
import co.piieel.catalogo.entity.Destino;
import co.piieel.catalogo.entity.EnlaceCampana;
import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.exception.ConflictoException;
import co.piieel.catalogo.exception.DatosInvalidosException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.repository.EnlaceCampanaRepository;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.service.EnlaceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EnlaceServiceImpl implements EnlaceService {

    private final EnlaceCampanaRepository enlaces;
    private final ProductoRepository productos;
    private final String urlTienda;
    private final String urlEnlaces;
    private final String whatsapp;

    public EnlaceServiceImpl(EnlaceCampanaRepository enlaces, ProductoRepository productos,
                             @Value("${piieel.tienda.url}") String urlTienda,
                             @Value("${piieel.enlaces.url}") String urlEnlaces,
                             @Value("${piieel.whatsapp.numero}") String whatsapp) {
        this.enlaces = enlaces;
        this.productos = productos;
        this.urlTienda = urlTienda;
        this.urlEnlaces = urlEnlaces;
        this.whatsapp = whatsapp;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnlaceResponse> listar() {
        return enlaces.findAllByOrderByIdDesc().stream().map(this::convertir).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EnlaceResponse buscar(Long id) {
        return convertir(obtener(id));
    }

    @Override
    public EnlaceResponse crear(EnlaceRequest datos) {
        return guardar(new EnlaceCampana(), datos);
    }

    @Override
    public EnlaceResponse actualizar(Long id, EnlaceRequest datos) {
        return guardar(obtener(id), datos);
    }

    @Override
    public void eliminar(Long id) {
        enlaces.delete(obtener(id));
    }

    @Override
    public URI resolver(String codigo) {
        EnlaceCampana enlace = enlaces.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el enlace " + codigo));
        Producto producto = enlace.getProducto();
        if (!enlace.isActivo() || !producto.isActivo()) {
            // La publicación puede seguir circulando: en vez de un error, la clienta llega al catálogo
            return URI.create(urlTienda + "/catalogo");
        }
        enlaces.sumarClic(enlace.getId());
        if (enlace.getDestino() == Destino.WHATSAPP) {
            String texto = "Hola PiiEEL, vi el uniforme %s en %s y quiero más información."
                    .formatted(producto.getNombre(), enlace.getPlataforma().getNombre());
            return URI.create("https://wa.me/" + whatsapp + "?text=" + UriUtils.encode(texto, StandardCharsets.UTF_8));
        }
        return URI.create(urlTienda + "/producto/" + producto.getId() + "?canal=" + enlace.getPlataforma());
    }

    private EnlaceResponse guardar(EnlaceCampana enlace, EnlaceRequest datos) {
        Producto producto = productos.findById(datos.productoId())
                .orElseThrow(() -> new DatosInvalidosException("No existe el producto con id " + datos.productoId()));
        String codigo = datos.codigo();
        if (codigo == null || codigo.isBlank()) {
            codigo = enlace.getCodigo() != null ? enlace.getCodigo() : generarCodigo();
        }
        if (!codigo.equalsIgnoreCase(enlace.getCodigo()) && enlaces.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictoException("Ya existe un enlace con el código " + codigo);
        }
        enlace.setCodigo(codigo);
        enlace.setProducto(producto);
        enlace.setPlataforma(datos.plataforma());
        enlace.setDestino(datos.destino());
        enlace.setActivo(datos.activo() == null || datos.activo());
        return convertir(enlaces.save(enlace));
    }

    private static String generarCodigo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private EnlaceCampana obtener(Long id) {
        return enlaces.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el enlace con id " + id));
    }

    private EnlaceResponse convertir(EnlaceCampana e) {
        return new EnlaceResponse(e.getId(), e.getCodigo(), urlEnlaces + "/r/" + e.getCodigo(),
                e.getProducto().getId(), e.getProducto().getNombre(), e.getPlataforma(), e.getDestino(),
                e.getClics(), e.isActivo());
    }
}
