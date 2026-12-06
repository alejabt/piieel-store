package co.piieel.gateway.seguridad;

import co.piieel.gateway.seguridad.ReglasAcceso.Tipo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;

import static org.assertj.core.api.Assertions.assertThat;

class ReglasAccesoTest {

    private final ReglasAcceso reglas = new ReglasAcceso();

    @ParameterizedTest
    @CsvSource({
            "GET,  /api/catalogo/productos,             PUBLICA",
            "HEAD, /api/catalogo/productos/1,           PUBLICA",
            "GET,  /r/verano,                           PUBLICA",
            "POST, /api/ventas/pedidos,                 PUBLICA",
            "POST, /api/usuarios/auth/login,            PUBLICA",
            "GET,  /api/ventas/pedidos,                 PROTEGIDA",
            "POST, /api/ventas/pedidos/1/pagos,         PROTEGIDA",
            "POST, /api/catalogo/productos,             PROTEGIDA",
            "GET,  /api/catalogo/variantes,             PROTEGIDA",
            "POST, /api/catalogo/variantes/reservar,    BLOQUEADA",
            "POST, /api/catalogo/variantes/liberar/,    BLOQUEADA",
    })
    void clasificaLasRutas(String metodo, String ruta, Tipo tipo) {
        assertThat(reglas.buscar(HttpMethod.valueOf(metodo), ruta).tipo()).isEqualTo(tipo);
    }

    @Test
    void elVendedorNoAdministra() {
        assertThat(roles("GET", "/api/usuarios/usuarios")).containsExactly("ADMIN");
        assertThat(roles("DELETE", "/api/ventas/pedidos/1")).containsExactly("ADMIN");
        assertThat(roles("GET", "/api/ventas/caja/resumen")).containsExactly("ADMIN");
        assertThat(roles("PUT", "/api/catalogo/productos/1")).containsExactly("ADMIN");
        assertThat(roles("PATCH", "/api/catalogo/variantes/1/stock")).contains("VENDEDOR");
        assertThat(roles("PATCH", "/api/ventas/pedidos/1/estado")).contains("VENDEDOR");
    }

    private Iterable<String> roles(String metodo, String ruta) {
        return reglas.buscar(HttpMethod.valueOf(metodo), ruta).roles();
    }
}
