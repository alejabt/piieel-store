package co.piieel.catalogo.service;

import co.piieel.catalogo.dto.TallaRequest;
import co.piieel.catalogo.dto.TallaResponse;

import java.util.List;

public interface TallaService {

    List<TallaResponse> listar();

    TallaResponse buscar(Long id);

    TallaResponse crear(TallaRequest datos);

    TallaResponse actualizar(Long id, TallaRequest datos);

    void eliminar(Long id);
}
