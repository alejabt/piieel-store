package co.piieel.ventas.service.impl;

import co.piieel.ventas.catalogo.CatalogoService;
import co.piieel.ventas.catalogo.ItemStock;
import co.piieel.ventas.entity.Pedido;
import co.piieel.ventas.service.InventarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
public class InventarioServiceImpl implements InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioServiceImpl.class);

    private final CatalogoService catalogo;

    public InventarioServiceImpl(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @Override
    public void reservar(Pedido pedido) {
        List<ItemStock> items = itemsEnStock(pedido);
        if (items.isEmpty()) {
            return;
        }
        catalogo.reservar(items);
        compensarSiFalla(pedido.getCodigo(), items);
    }

    @Override
    public void liberar(Pedido pedido) {
        List<ItemStock> items = itemsEnStock(pedido);
        if (!items.isEmpty()) {
            catalogo.liberar(items);
        }
    }

    /** La reserva queda en otra base de datos: si la transacción de ventas se deshace, hay que deshacerla aparte. */
    private void compensarSiFalla(String codigo, List<ItemStock> items) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int estado) {
                if (estado == STATUS_ROLLED_BACK) {
                    try {
                        catalogo.liberar(items);
                    } catch (RuntimeException e) {
                        log.error("El pedido {} no se guardó y su stock quedó reservado: {}", codigo, items, e);
                    }
                }
            }
        });
    }

    private static List<ItemStock> itemsEnStock(Pedido pedido) {
        return pedido.getDetalles().stream()
                .filter(detalle -> !detalle.isPorEncargo())
                .map(detalle -> new ItemStock(detalle.getVarianteId(), detalle.getCantidad()))
                .toList();
    }
}
