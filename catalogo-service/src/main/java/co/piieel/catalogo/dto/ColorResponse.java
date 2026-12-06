package co.piieel.catalogo.dto;

import java.util.List;

public record ColorResponse(
        String color,
        List<ImagenResponse> imagenes,
        List<VarianteTiendaResponse> variantes) {
}
