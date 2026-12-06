package co.piieel.catalogo.carga;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;

import java.math.BigDecimal;

/** Una fila del inventario en CSV, ya traducida a los datos que usa el sistema. */
public record FilaInventario(
        String producto,
        String linea,
        String color,
        String descripcion,
        String tallaBlusa,
        String tallaPantalon,
        Pieza pieza,
        Tela tela,
        Genero genero,
        BigDecimal precio,
        Origen origen,
        int stock) {
}
