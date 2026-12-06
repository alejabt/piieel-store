package co.piieel.usuarios.service.impl;

import co.piieel.usuarios.dto.LoginRequest;
import co.piieel.usuarios.entity.Rol;
import co.piieel.usuarios.entity.Usuario;
import co.piieel.usuarios.exception.AccesoDenegadoException;
import co.piieel.usuarios.exception.CredencialesInvalidasException;
import co.piieel.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AutenticacionServiceImplTest {

    private static final LoginRequest CORRECTO = new LoginRequest(" Ana@Piieel.co ", "clave-buena");
    private static final LoginRequest INCORRECTO = new LoginRequest("ana@piieel.co", "clave-mala");

    private final Usuario ana = new Usuario();
    private AutenticacionServiceImpl servicio;

    @BeforeEach
    void preparar() {
        BCryptPasswordEncoder codificador = new BCryptPasswordEncoder(4);
        ana.setEmail("ana@piieel.co");
        ana.setNombre("Ana");
        ana.setRol(Rol.ADMIN);
        ana.setPasswordHash(codificador.encode("clave-buena"));
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        when(usuarios.buscarParaLogin("ana@piieel.co")).thenReturn(Optional.of(ana));
        servicio = new AutenticacionServiceImpl(usuarios, codificador,
                new TokenServiceImpl("un-secreto-de-prueba-de-mas-de-32-caracteres", Duration.ofHours(8)));
    }

    @Test
    void entregaTokenYReiniciaLosIntentos() {
        ana.setIntentosFallidos(3);
        assertThat(servicio.login(CORRECTO).token()).isNotBlank();
        assertThat(ana.getIntentosFallidos()).isZero();
    }

    @Test
    void alQuintoIntentoFallidoBloqueaLaCuenta() {
        for (int i = 1; i < AutenticacionServiceImpl.MAX_INTENTOS; i++) {
            assertThatThrownBy(() -> servicio.login(INCORRECTO)).isInstanceOf(CredencialesInvalidasException.class);
        }
        assertThatThrownBy(() -> servicio.login(INCORRECTO)).isInstanceOf(AccesoDenegadoException.class);
        // Ni siquiera con la contraseña correcta se puede entrar mientras dure el bloqueo
        assertThatThrownBy(() -> servicio.login(CORRECTO)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void cuandoVenceElBloqueoPuedeEntrar() {
        ana.setIntentosFallidos(5);
        ana.setBloqueadoHasta(LocalDateTime.now().minusMinutes(1));
        assertThat(servicio.login(CORRECTO).rol()).isEqualTo(Rol.ADMIN);
    }

    @Test
    void usuarioInactivoNoEntra() {
        ana.setActivo(false);
        assertThatThrownBy(() -> servicio.login(CORRECTO)).isInstanceOf(AccesoDenegadoException.class);
    }
}
