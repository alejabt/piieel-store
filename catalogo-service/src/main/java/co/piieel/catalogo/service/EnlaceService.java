package co.piieel.catalogo.service;

import co.piieel.catalogo.dto.EnlaceRequest;
import co.piieel.catalogo.dto.EnlaceResponse;

import java.net.URI;
import java.util.List;

public interface EnlaceService {

    List<EnlaceResponse> listar();

    EnlaceResponse buscar(Long id);

    EnlaceResponse crear(EnlaceRequest datos);

    EnlaceResponse actualizar(Long id, EnlaceRequest datos);

    void eliminar(Long id);

    /** Cuenta la visita y devuelve a dónde hay que enviar a la persona. */
    URI resolver(String codigo);
}
