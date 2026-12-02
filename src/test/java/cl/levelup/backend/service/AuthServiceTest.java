package cl.levelup.backend.service;

import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.dto.AuthResponse;
import cl.levelup.backend.dto.LoginRequest;
import cl.levelup.backend.dto.RegistroRequest;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.UsuarioRepository;
import cl.levelup.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    /** "Hoy" fijo: 29 de noviembre de 2026. */
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-29T15:00:00Z"), ZoneId.of("America/Santiago"));

    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    private AuthService servicio;

    @BeforeEach
    void preparar() {
        servicio = new AuthService(usuarios, passwordEncoder, authenticationManager, jwtService, RELOJ);
    }

    @Test
    void registraUnClienteConContrasenaEncriptadaYCorreoEnMinusculas() {
        when(usuarios.existsByEmailIgnoreCase("nuevo@gmail.com")).thenReturn(false);
        when(usuarios.existsByRun("19011022K")).thenReturn(false);
        when(passwordEncoder.encode("secreto1")).thenReturn("HASH");
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generarToken(any(Usuario.class))).thenReturn("token-de-prueba");
        when(jwtService.getExpiracionEnSegundos()).thenReturn(7200L);

        AuthResponse respuesta = servicio.registrar(registro("Nuevo@Gmail.com", "19011022k", LocalDate.of(2000, 5, 17)));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(guardado.capture());
        assertEquals("nuevo@gmail.com", guardado.getValue().getEmail());
        assertEquals("19011022K", guardado.getValue().getRun());
        assertEquals("HASH", guardado.getValue().getPassword());
        assertEquals(Rol.CLIENTE, guardado.getValue().getRol());

        assertEquals("token-de-prueba", respuesta.token());
        assertEquals("Bearer", respuesta.tipo());
        assertEquals(Rol.CLIENTE, respuesta.usuario().rol());
    }

    @Test
    void rechazaALosMenoresDe18() {
        // Cumple 18 mañana (30 de noviembre de 2008): hoy todavía tiene 17.
        RegistroRequest solicitud = registro("joven@gmail.com", "19011022K", LocalDate.of(2008, 11, 30));

        assertThrows(ReglaNegocioException.class, () -> servicio.registrar(solicitud));
        verify(usuarios, never()).save(any());
    }

    @Test
    void aceptaAQuienCumple18Hoy() {
        when(usuarios.existsByEmailIgnoreCase("justo@gmail.com")).thenReturn(false);
        when(usuarios.existsByRun("19011022K")).thenReturn(false);
        when(passwordEncoder.encode("secreto1")).thenReturn("HASH");
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generarToken(any(Usuario.class))).thenReturn("t");

        AuthResponse respuesta = servicio.registrar(registro("justo@gmail.com", "19011022K", LocalDate.of(2008, 11, 29)));

        assertEquals("justo@gmail.com", respuesta.usuario().email());
    }

    @Test
    void rechazaCorreosDeDominiosNoPermitidos() {
        RegistroRequest solicitud = registro("alguien@hotmail.com", "19011022K", LocalDate.of(2000, 1, 1));

        assertThrows(ReglaNegocioException.class, () -> servicio.registrar(solicitud));
        verify(usuarios, never()).save(any());
    }

    @Test
    void aceptaLosDominiosDuoc() {
        when(usuarios.existsByEmailIgnoreCase("alumno@duoc.cl")).thenReturn(false);
        when(usuarios.existsByRun("19011022K")).thenReturn(false);
        when(passwordEncoder.encode("secreto1")).thenReturn("HASH");
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generarToken(any(Usuario.class))).thenReturn("t");

        AuthResponse respuesta = servicio.registrar(registro("alumno@duoc.cl", "19011022K", LocalDate.of(2000, 1, 1)));

        assertEquals("alumno@duoc.cl", respuesta.usuario().email());
    }

    @Test
    void rechazaUnaRegionInvalida() {
        RegistroRequest solicitud = new RegistroRequest("19011022K", "Ana", "Pérez", LocalDate.of(2000, 1, 1),
                "ana@gmail.com", "secreto1", "Narnia", "Comuna", "Calle 1");

        assertThrows(ReglaNegocioException.class, () -> servicio.registrar(solicitud));
    }

    @Test
    void rechazaUnCorreoYaRegistrado() {
        when(usuarios.existsByEmailIgnoreCase("repetido@gmail.com")).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.registrar(registro("repetido@gmail.com", "19011022K", LocalDate.of(2000, 1, 1))));
        verify(usuarios, never()).save(any());
    }

    @Test
    void rechazaUnRunYaRegistrado() {
        when(usuarios.existsByEmailIgnoreCase("nuevo@gmail.com")).thenReturn(false);
        when(usuarios.existsByRun("19011022K")).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.registrar(registro("nuevo@gmail.com", "19011022K", LocalDate.of(2000, 1, 1))));
    }

    @Test
    void elLoginCorrectoEntregaUnToken() {
        Usuario usuario = new Usuario();
        usuario.setId(5L);
        usuario.setEmail("cliente@levelup.cl");
        usuario.setNombre("Cliente");
        usuario.setRol(Rol.CLIENTE);
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken("cliente@levelup.cl", null));
        when(usuarios.findByEmailIgnoreCase("cliente@levelup.cl")).thenReturn(Optional.of(usuario));
        when(jwtService.generarToken(usuario)).thenReturn("jwt");
        when(jwtService.getExpiracionEnSegundos()).thenReturn(3600L);

        AuthResponse respuesta = servicio.login(new LoginRequest(" cliente@levelup.cl ", "cliente1234"));

        assertEquals("jwt", respuesta.token());
        assertEquals(3600L, respuesta.expiraEnSegundos());
        assertEquals(5L, respuesta.usuario().id());
    }

    @Test
    void elLoginConClaveIncorrectaPropagaElErrorDeAutenticacion() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("mala"));

        assertThrows(BadCredentialsException.class,
                () -> servicio.login(new LoginRequest("cliente@levelup.cl", "incorrecta")));
        verify(jwtService, never()).generarToken(any());
    }

    private static RegistroRequest registro(String email, String run, LocalDate nacimiento) {
        return new RegistroRequest(run, "Ana", "Pérez", nacimiento, email, "secreto1",
                "Metropolitana de Santiago", "San Bernardo", "Calle Falsa 123");
    }
}
