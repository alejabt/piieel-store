package co.piieel.usuarios.controller;

import co.piieel.usuarios.dto.LoginRequest;
import co.piieel.usuarios.dto.LoginResponse;
import co.piieel.usuarios.service.AutenticacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/auth")
@Tag(name = "Autenticación")
public class AutenticacionController {

    private final AutenticacionService servicio;

    public AutenticacionController(AutenticacionService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/login")
    @Operation(summary = "Entrega un JWT válido por 8 horas",
            description = "Se envía en cada petición al gateway como 'Authorization: Bearer <token>'")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }
}
