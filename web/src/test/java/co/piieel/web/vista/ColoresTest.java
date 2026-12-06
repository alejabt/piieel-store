package co.piieel.web.vista;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ColoresTest {

    private final Colores colores = new Colores();

    @Test
    void separaLosDosColoresDeUnaCombinacion() {
        assertThat(colores.principal("Fucsia con negro")).isEqualTo(colores.principal("Fucsia"));
        assertThat(colores.secundario("Fucsia con negro")).isEqualTo(colores.principal("Negro"));
        assertThat(colores.secundario("Lila")).isEqualTo(colores.principal("Lila"));
    }

    @Test
    void unColorDesconocidoUsaElTonoNeutro() {
        assertThat(colores.principal("Por confirmar")).isEqualTo(colores.principal(null));
    }
}
