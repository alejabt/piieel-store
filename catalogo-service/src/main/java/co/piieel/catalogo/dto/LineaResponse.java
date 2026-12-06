package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Linea;

public record LineaResponse(Long id, String nombre, String descripcion) {

    public static LineaResponse de(Linea linea) {
        return new LineaResponse(linea.getId(), linea.getNombre(), linea.getDescripcion());
    }
}
