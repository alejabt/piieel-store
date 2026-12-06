package co.piieel.ventas.service;

import co.piieel.ventas.dto.ClienteRequest;
import co.piieel.ventas.dto.ClienteResponse;
import co.piieel.ventas.entity.Cliente;

import java.util.List;

public interface ClienteService {

    /** @param texto parte del nombre, la empresa o el celular; vacío para todos */
    List<ClienteResponse> listar(String texto);

    ClienteResponse buscar(Long id);

    ClienteResponse crear(ClienteRequest datos);

    ClienteResponse actualizar(Long id, ClienteRequest datos);

    /**
     * Busca por celular y, si es nueva, la registra. Si ya existe no le cambia los datos: el formulario
     * de la tienda es público y cualquiera podría escribir el celular de otra persona.
     */
    Cliente obtenerOCrear(ClienteRequest datos);
}
