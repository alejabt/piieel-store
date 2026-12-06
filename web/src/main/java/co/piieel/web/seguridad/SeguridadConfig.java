package co.piieel.web.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CsrfException;

/** La protección CSRF viene activa por defecto: Thymeleaf agrega el token a cada formulario con th:action. */
@Configuration
public class SeguridadConfig {

    /** Solo se ejecuta JavaScript propio o de Bootstrap: un texto malicioso guardado en un pedido no correría. */
    private static final String CSP = "default-src 'self'; "
            + "script-src 'self' https://cdn.jsdelivr.net; "
            + "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com; "
            + "font-src https://cdn.jsdelivr.net https://fonts.gstatic.com; "
            + "img-src 'self' data:; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers("/admin/login").permitAll()
                        .requestMatchers("/admin/pedidos/**", "/admin/inventario/**", "/admin/clientes/**")
                        .hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .formLogin(login -> login
                        .loginPage("/admin/login")
                        .usernameParameter("email")
                        .successHandler(alEntrar())
                        .failureUrl("/admin/login"))
                .logout(salida -> salida
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?salida"))
                .exceptionHandling(errores -> errores.accessDeniedHandler(sinPermiso()))
                .headers(cabeceras -> cabeceras.contentSecurityPolicy(csp -> csp.policyDirectives(CSP)))
                .build();
    }

    private static AuthenticationSuccessHandler alEntrar() {
        return (peticion, respuesta, autenticacion) -> {
            boolean admin = autenticacion.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            respuesta.sendRedirect(admin ? "/admin" : "/admin/pedidos");
        };
    }

    private static AccessDeniedHandler sinPermiso() {
        return (peticion, respuesta, error) -> {
            boolean panel = peticion.getRequestURI().startsWith("/admin");
            if (error instanceof CsrfException) {
                // Casi siempre es un formulario que quedó abierto hasta que venció la sesión
                respuesta.sendRedirect(panel ? "/admin/login?expirada" : "/carrito");
            } else {
                respuesta.sendRedirect("/admin/pedidos");
            }
        };
    }
}
