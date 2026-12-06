package co.piieel.catalogo.service;

import co.piieel.catalogo.dto.LineaRequest;
import co.piieel.catalogo.dto.LineaResponse;

import java.util.List;

public interface LineaService {

    List<LineaResponse> listar();

    LineaResponse buscar(Long id);

    LineaResponse crear(LineaRequest datos);

    LineaResponse actualizar(Long id, LineaRequest datos);

    void eliminar(Long id);
}
