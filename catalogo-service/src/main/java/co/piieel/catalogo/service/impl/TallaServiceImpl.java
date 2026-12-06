package co.piieel.catalogo.service.impl;

import co.piieel.catalogo.dto.TallaRequest;
import co.piieel.catalogo.dto.TallaResponse;
import co.piieel.catalogo.entity.Talla;
import co.piieel.catalogo.exception.ConflictoException;
import co.piieel.catalogo.exception.RecursoNoEncontradoException;
import co.piieel.catalogo.repository.TallaRepository;
import co.piieel.catalogo.repository.VarianteRepository;
import co.piieel.catalogo.service.TallaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TallaServiceImpl implements TallaService {

    private final TallaRepository tallas;
    private final VarianteRepository variantes;

    public TallaServiceImpl(TallaRepository tallas, VarianteRepository variantes) {
        this.tallas = tallas;
        this.variantes = variantes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TallaResponse> listar() {
        return tallas.findAllByOrderByOrden().stream().map(TallaResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TallaResponse buscar(Long id) {
        return TallaResponse.de(obtener(id));
    }

    @Override
    public TallaResponse crear(TallaRequest datos) {
        return guardar(new Talla(), datos);
    }

    @Override
    public TallaResponse actualizar(Long id, TallaRequest datos) {
        return guardar(obtener(id), datos);
    }

    @Override
    public void eliminar(Long id) {
        Talla talla = obtener(id);
        if (variantes.existsByTallaBlusaIdOrTallaPantalonId(id, id)) {
            throw new ConflictoException("La talla " + talla.getNombre() + " está en uso y no se puede eliminar");
        }
        tallas.delete(talla);
    }

    private TallaResponse guardar(Talla talla, TallaRequest datos) {
        String nombre = datos.nombre().trim().toUpperCase();
        tallas.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId().equals(talla.getId()))
                .ifPresent(otra -> {
                    throw new ConflictoException("Ya existe la talla " + otra.getNombre());
                });
        talla.setNombre(nombre);
        talla.setOrden(datos.orden());
        return TallaResponse.de(tallas.save(talla));
    }

    private Talla obtener(Long id) {
        return tallas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la talla con id " + id));
    }
}
