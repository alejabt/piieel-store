package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Destino;
import co.piieel.catalogo.entity.Plataforma;

/** @param url dirección completa para pegar en la publicación */
public record EnlaceResponse(
        Long id,
        String codigo,
        String url,
        Long productoId,
        String productoNombre,
        Plataforma plataforma,
        Destino destino,
        long clics,
        boolean activo) {
}
