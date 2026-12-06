package co.piieel.catalogo.carga;

import co.piieel.catalogo.entity.Genero;
import co.piieel.catalogo.entity.Origen;
import co.piieel.catalogo.entity.Pieza;
import co.piieel.catalogo.entity.Tela;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LectorInventarioTest {

    private static final String ENCABEZADO = "seccion,estilo,descripcion,talla,pieza,unidades,precio_unitario,origen,nota";

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            Jogger verde oliva                  | Verde oliva
            Azul cielo oscuro (cierre corto)    | Azul cielo oscuro
            Gris con azul cielo oscuro          | Gris con azul cielo oscuro
            Magenta con gris, polo, bota ancha  | Magenta con gris
            Mandarino con cierre corto con gris | Mandarino con gris
            Mandarino con cierre corto y bolsillos | Mandarino
            Café con abano                      | Café con abano
            Polo bota ancha                     | Por confirmar
            """)
    void extraeElColorDeLaDescripcion(String descripcion, String color) {
        assertThat(LectorInventario.extraerColor(descripcion)).isEqualTo(color);
    }

    @Test
    void tallaCombinadaSeparaBlusaYPantalon() {
        FilaInventario fila = leer("Tallas combinadas,Azur,Palo de rosa cuello militar,S-M,"
                + "Blusa y pantalón de distinta talla,1,180000,Propio,\"Blusa S, pantalón M\"");
        assertThat(fila.tallaBlusa()).isEqualTo("S");
        assertThat(fila.tallaPantalon()).isEqualTo("M");
        assertThat(fila.pieza()).isEqualTo(Pieza.CONJUNTO);
        assertThat(fila.linea()).isEqualTo("Esencial");
    }

    @Test
    void losBlancosSonDeLuzDeVida() {
        FilaInventario fila = leer("Blancos,Clásico,Clásico con líneas negras,M,Conjunto,1,150000,Medellín,");
        assertThat(fila.linea()).isEqualTo("Luz de Vida");
        assertThat(fila.color()).isEqualTo("Blanco");
        assertThat(fila.origen()).isEqualTo(Origen.REVENTA);
    }

    @Test
    void soloBlusaNoLlevaTallaDePantalon() {
        FilaInventario fila = leer("Color,Coral Vital,Salmón,XXS,Solo blusa,1,50000,Propio,");
        assertThat(fila.pieza()).isEqualTo(Pieza.BLUSA);
        assertThat(fila.tallaPantalon()).isNull();
    }

    @Test
    void telaPremiumYHombres() {
        assertThat(leer("Tela premium,Aura,Negro elegante,XS,Conjunto,1,239000,Propio,").tela()).isEqualTo(Tela.PREMIUM);
        assertThat(leer("Tela premium,Nova,Mandarino,M,Conjunto,1,239000,Propio,").linea()).isEqualTo("Premium");
        assertThat(leer("Hombres,Clásico,Negro,M,Conjunto,1,180000,Propio,").genero()).isEqualTo(Genero.HOMBRE);
    }

    private static FilaInventario leer(String fila) {
        return LectorInventario.leer(List.of(ENCABEZADO, fila)).getFirst();
    }
}
