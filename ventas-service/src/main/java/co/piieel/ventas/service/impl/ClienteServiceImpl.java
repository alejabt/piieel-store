package co.piieel.ventas.service.impl;

import co.piieel.ventas.dto.ClienteRequest;
import co.piieel.ventas.dto.ClienteResponse;
import co.piieel.ventas.entity.Cliente;
import co.piieel.ventas.entity.TipoCliente;
import co.piieel.ventas.exception.ConflictoException;
import co.piieel.ventas.exception.RecursoNoEncontradoException;
import co.piieel.ventas.repository.ClienteRepository;
import co.piieel.ventas.service.ClienteService;
import co.piieel.ventas.service.Telefonos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clientes;

    public ClienteServiceImpl(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String texto) {
        return clientes.buscar(texto == null ? "" : texto.trim()).stream().map(ClienteResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return ClienteResponse.de(obtener(id));
    }

    @Override
    public ClienteResponse crear(ClienteRequest datos) {
        return ClienteResponse.de(guardar(new Cliente(), datos));
    }

    @Override
    public ClienteResponse actualizar(Long id, ClienteRequest datos) {
        return ClienteResponse.de(guardar(obtener(id), datos));
    }

    @Override
    public Cliente obtenerOCrear(ClienteRequest datos) {
        return clientes.findByTelefono(Telefonos.normalizar(datos.telefono()))
                .orElseGet(() -> guardar(new Cliente(), datos));
    }

    private Cliente guardar(Cliente cliente, ClienteRequest datos) {
        String telefono = Telefonos.normalizar(datos.telefono());
        clientes.findByTelefono(telefono)
                .filter(otro -> !otro.getId().equals(cliente.getId()))
                .ifPresent(otro -> {
                    throw new ConflictoException("Ya hay un cliente con el celular " + telefono + ": " + otro.getNombre());
                });
        cliente.setNombre(datos.nombre().trim());
        cliente.setTelefono(telefono);
        cliente.setTipo(datos.tipo() == null ? TipoCliente.PERSONA : datos.tipo());
        cliente.setEmpresa(datos.empresa());
        cliente.setCiudad(datos.ciudad());
        cliente.setDireccion(datos.direccion());
        return clientes.save(cliente);
    }

    private Cliente obtener(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con id " + id));
    }
}
