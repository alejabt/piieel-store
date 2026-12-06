package co.piieel.catalogo.service;

import co.piieel.catalogo.dto.ImagenResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ImagenService {

    /** @param color color al que pertenece la foto, o null si es general del modelo */
    ImagenResponse agregar(Long productoId, MultipartFile archivo, String color);

    void eliminar(Long productoId, Long imagenId);
}
