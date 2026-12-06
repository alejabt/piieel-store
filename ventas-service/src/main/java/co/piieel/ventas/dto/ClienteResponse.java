package co.piieel.ventas.dto;

import co.piieel.ventas.entity.Cliente;
import co.piieel.ventas.entity.TipoCliente;

import java.math.BigDecimal;

public record ClienteResponse(Long id, String nombre, String telefono, TipoCliente tipo, String empresa,
                              String ciudad, String direccion, BigDecimal saldoFavor) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNombre(), c.getTelefono(), c.getTipo(), c.getEmpresa(),
                c.getCiudad(), c.getDireccion(), c.getSaldoFavor());
    }
}
