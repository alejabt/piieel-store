package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.ImagenProducto;

public record ImagenResponse(Long id, String color, String archivo, String url, int orden) {

    public static ImagenResponse de(ImagenProducto imagen) {
        return new ImagenResponse(imagen.getId(), imagen.getColor(), imagen.getArchivo(),
                "/api/catalogo/imagenes/" + imagen.getArchivo(), imagen.getOrden());
    }
}
