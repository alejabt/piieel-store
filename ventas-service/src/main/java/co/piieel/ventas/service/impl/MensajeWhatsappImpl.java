package co.piieel.ventas.service.impl;

import co.piieel.ventas.dto.ClienteRequest;
import co.piieel.ventas.dto.PedidoRequest;
import co.piieel.ventas.entity.DetallePedido;
import co.piieel.ventas.entity.ModalidadPago;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.service.MensajeWhatsapp;
import co.piieel.ventas.service.Pesos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Component
public class MensajeWhatsappImpl implements MensajeWhatsapp {

    private final String numero;

    public MensajeWhatsappImpl(@Value("${piieel.whatsapp.numero}") String numero) {
        this.numero = numero;
    }

    @Override
    public String enlace(Pedido pedido, PedidoRequest datos) {
        return "https://wa.me/" + numero + "?text=" + UriUtils.encode(texto(pedido, datos), StandardCharsets.UTF_8);
    }

    private static String texto(Pedido pedido, PedidoRequest datos) {
        StringBuilder texto = new StringBuilder("Hola PiiEEL, quiero hacer este pedido:\n\n*")
                .append(pedido.getCodigo()).append("*\n");
        for (DetallePedido d : pedido.getDetalles()) {
            texto.append("• ").append(d.getCantidad()).append(" x ").append(d.getProductoNombre())
                    .append(" ").append(d.getColor()).append(", talla ").append(d.getTalla());
            if (d.getDescripcion() != null) {
                texto.append(" (").append(d.getDescripcion()).append(")");
            }
            texto.append(": ").append(Pesos.formato(d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()))));
            if (d.isPorEncargo()) {
                texto.append(" _por encargo_");
            }
            if (tieneTexto(d.getPersonalizacion())) {
                texto.append("\n   Bordado: ").append(d.getPersonalizacion());
            }
            texto.append("\n");
        }
        texto.append("\n");
        if (pedido.getDescuento().signum() > 0) {
            texto.append("Descuento: -").append(Pesos.formato(pedido.getDescuento())).append("\n");
        }
        if (pedido.getValorBordado().signum() > 0) {
            texto.append("Bordado: ").append(Pesos.formato(pedido.getValorBordado())).append("\n");
        }
        texto.append("*Total: ").append(Pesos.formato(pedido.getTotal())).append("*\n");
        texto.append(pedido.getModalidad() == ModalidadPago.SEPARAR
                ? "Lo quiero separar con la mitad: " + Pesos.formato(pedido.abonoMinimo())
                : "Lo quiero pagar completo");

        // Se usan los datos que la clienta acaba de escribir, no los guardados
        ClienteRequest cliente = datos.cliente();
        texto.append("\n\nNombre: ").append(cliente.nombre().trim())
                .append("\nCelular: ").append(cliente.telefono().trim());
        if (tieneTexto(cliente.ciudad())) {
            texto.append("\nCiudad: ").append(cliente.ciudad().trim());
        }
        if (tieneTexto(cliente.direccion())) {
            texto.append("\nDirección: ").append(cliente.direccion().trim());
        }
        return texto.toString();
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
