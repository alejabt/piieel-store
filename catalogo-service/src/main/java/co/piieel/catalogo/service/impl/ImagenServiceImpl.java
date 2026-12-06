package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.dto.ImagenResponse;
import co.piieel.catalogo.entity.ImagenProducto;
import co.piieel.catalogo.entity.Producto;
import co.piieel.catalogo.exception.DatosInvalidosException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.repository.ImagenProductoRepository;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.service.AlmacenFotos;
import co.piieel.catalogo.service.ImagenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class ImagenServiceImpl implements ImagenService {

    private final ImagenProductoRepository imagenes;
    private final ProductoRepository productos;
    private final AlmacenFotos fotos;

    public ImagenServiceImpl(ImagenProductoRepository imagenes, ProductoRepository productos, AlmacenFotos fotos) {
        this.imagenes = imagenes;
        this.productos = productos;
        this.fotos = fotos;
    }

    @Override
    public ImagenResponse agregar(Long productoId, MultipartFile archivo, String color) {
        Producto producto = productos.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + productoId));
        if (color != null && color.length() > 60) {
            throw new DatosInvalidosException("El color admite máximo 60 caracteres");
        }
        ImagenProducto imagen = new ImagenProducto();
        imagen.setProducto(producto);
        imagen.setColor(color == null || color.isBlank() ? null : color.trim());
        imagen.setOrden(imagenes.ultimoOrden(productoId) + 1);
        imagen.setArchivo(fotos.guardar(archivo));
        return ImagenResponse.de(imagenes.save(imagen));
    }

    @Override
    public void eliminar(Long productoId, Long imagenId) {
        ImagenProducto imagen = imagenes.findByIdAndProductoId(imagenId, productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe esa foto en el producto"));
        imagenes.delete(imagen);
        imagenes.flush();
        fotos.eliminar(imagen.getArchivo());
    }
}
