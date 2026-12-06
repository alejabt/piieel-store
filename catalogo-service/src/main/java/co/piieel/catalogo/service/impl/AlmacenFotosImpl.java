package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.exception.DatosInvalidosException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.service.AlmacenFotos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class AlmacenFotosImpl implements AlmacenFotos {

    private static final Logger log = LoggerFactory.getLogger(AlmacenFotosImpl.class);

    /** Solo se sirven nombres generados por esta clase, así nadie puede pedir otros archivos del servidor. */
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[0-9a-f-]{36}\\.(jpg|png|webp)");

    private final Path carpeta;

    public AlmacenFotosImpl(@Value("${piieel.fotos.carpeta}") String carpeta) throws IOException {
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
        Files.createDirectories(this.carpeta);
    }

    @Override
    public String guardar(MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new DatosInvalidosException("El archivo está vacío");
        }
        try {
            String nombre = UUID.randomUUID() + "." + detectarExtension(archivo);
            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, carpeta.resolve(nombre));
            }
            return nombre;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la foto", e);
        }
    }

    @Override
    public String importar(Path origen) throws IOException {
        String archivo = origen.getFileName().toString();
        String nombre = UUID.randomUUID() + archivo.substring(archivo.lastIndexOf('.'));
        Files.copy(origen, carpeta.resolve(validar(nombre)));
        return nombre;
    }

    @Override
    public Resource cargar(String nombre) {
        Path ruta = carpeta.resolve(validar(nombre));
        if (!Files.isRegularFile(ruta)) {
            throw new RecursoNoEncontradoException("No existe la imagen " + nombre);
        }
        return new FileSystemResource(ruta);
    }

    @Override
    public void eliminar(String nombre) {
        try {
            Files.deleteIfExists(carpeta.resolve(validar(nombre)));
        } catch (IOException e) {
            log.warn("No se pudo borrar la foto {}", nombre, e);
        }
    }

    private static String validar(String nombre) {
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new RecursoNoEncontradoException("No existe la imagen solicitada");
        }
        return nombre;
    }

    /** Mira los primeros bytes del archivo: la extensión y el tipo que manda el navegador se pueden falsificar. */
    private static String detectarExtension(MultipartFile archivo) throws IOException {
        byte[] inicio;
        try (InputStream entrada = archivo.getInputStream()) {
            inicio = entrada.readNBytes(12);
        }
        String texto = new String(inicio, StandardCharsets.ISO_8859_1);
        if (texto.startsWith("ÿØÿ")) {
            return "jpg";
        }
        if (texto.startsWith("\u0089PNG")) {
            return "png";
        }
        if (texto.startsWith("RIFF") && texto.endsWith("WEBP")) {
            return "webp";
        }
        throw new DatosInvalidosException("La foto debe ser JPG, PNG o WebP");
    }
}
