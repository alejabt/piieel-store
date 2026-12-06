package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.dto.LineaRequest;
import co.piieel.catalogo.dto.LineaResponse;
import co.piieel.catalogo.entity.Linea;
import co.piieel.catalogo.exception.ConflictoException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.repository.LineaRepository;
import co.piieel.catalogo.repository.ProductoRepository;
import co.piieel.catalogo.service.LineaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LineaServiceImpl implements LineaService {

    private final LineaRepository lineas;
    private final ProductoRepository productos;

    public LineaServiceImpl(LineaRepository lineas, ProductoRepository productos) {
        this.lineas = lineas;
        this.productos = productos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LineaResponse> listar() {
        return lineas.findAll().stream().map(LineaResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LineaResponse buscar(Long id) {
        return LineaResponse.de(obtener(id));
    }

    @Override
    public LineaResponse crear(LineaRequest datos) {
        return guardar(new Linea(), datos);
    }

    @Override
    public LineaResponse actualizar(Long id, LineaRequest datos) {
        return guardar(obtener(id), datos);
    }

    @Override
    public void eliminar(Long id) {
        Linea linea = obtener(id);
        if (productos.existsByLineaId(id)) {
            throw new ConflictoException("La línea " + linea.getNombre() + " tiene productos y no se puede eliminar");
        }
        lineas.delete(linea);
    }

    private LineaResponse guardar(Linea linea, LineaRequest datos) {
        String nombre = datos.nombre().trim();
        lineas.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId().equals(linea.getId()))
                .ifPresent(otra -> {
                    throw new ConflictoException("Ya existe la línea " + otra.getNombre());
                });
        linea.setNombre(nombre);
        linea.setDescripcion(datos.descripcion());
        return LineaResponse.de(lineas.save(linea));
    }

    private Linea obtener(Long id) {
        return lineas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la línea con id " + id));
    }
}
