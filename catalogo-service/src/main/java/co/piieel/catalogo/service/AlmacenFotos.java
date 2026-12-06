package co.piieel.catalogo.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/** Guarda las fotos en disco (en Docker, el volumen "fotos"). */
public interface AlmacenFotos {

    /** Valida que sea una imagen JPG, PNG o WebP y devuelve el nombre con el que quedó guardada. */
    String guardar(MultipartFile archivo);

    Resource cargar(String nombre);

    void eliminar(String nombre);
}
