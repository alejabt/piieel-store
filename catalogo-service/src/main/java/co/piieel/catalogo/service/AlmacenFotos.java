package co.piieel.catalogo.service;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/** Guarda las fotos en disco (en Docker, el volumen "fotos"). */
public interface AlmacenFotos {

    /** Valida que sea una imagen JPG, PNG o WebP y devuelve el nombre con el que quedó guardada. */
    String guardar(MultipartFile archivo);

    /** Copia una foto que ya está en el disco del servidor. Devuelve el nombre con el que quedó. */
    String importar(Path origen) throws IOException;

    Resource cargar(String nombre);

    void eliminar(String nombre);
}
