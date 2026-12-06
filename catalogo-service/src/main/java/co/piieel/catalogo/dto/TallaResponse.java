package co.piieel.catalogo.dto;

import co.piieel.catalogo.entity.Talla;

public record TallaResponse(Long id, String nombre, Integer orden) {

    public static TallaResponse de(Talla talla) {
        return talla == null ? null : new TallaResponse(talla.getId(), talla.getNombre(), talla.getOrden());
    }
}
