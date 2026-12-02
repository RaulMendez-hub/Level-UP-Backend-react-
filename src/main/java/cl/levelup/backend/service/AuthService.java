package cl.levelup.backend.service;

import cl.levelup.backend.domain.Regiones;
import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.dto.AuthResponse;
import cl.levelup.backend.dto.LoginRequest;
import cl.levelup.backend.dto.RegistroRequest;
import cl.levelup.backend.dto.UsuarioResponse;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.UsuarioRepository;
import cl.levelup.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Locale;

/** Registro de clientes e inicio de sesión (entrega el token JWT). */
@Service
public class AuthService {

    /** Mismos dominios que anuncia el formulario de registro. */
    static final List<String> DOMINIOS_PERMITIDOS = List.of("duoc.cl", "profesor.duoc.cl", "gmail.com");
    static final int EDAD_MINIMA = 18;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final Clock reloj;

    public AuthService(UsuarioRepository usuarios,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       Clock reloj) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.reloj = reloj;
    }

    /**
     * Crea una cuenta de cliente. Reglas: correo @duoc.cl, @profesor.duoc.cl o @gmail.com, mayor de 18 años,
     * región válida y correo/RUN no registrados. El rol siempre es CLIENTE (nadie se registra como administrador).
     */
    @Transactional
    public AuthResponse registrar(RegistroRequest datos) {
        String email = datos.email().trim().toLowerCase(Locale.ROOT);
        String run = datos.run().trim().toUpperCase(Locale.ROOT);

        validarDominio(email);
        validarEdad(datos.fechaNacimiento());
        if (!Regiones.esValida(datos.region())) {
            throw new ReglaNegocioException("La región seleccionada no es válida.");
        }
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe un usuario registrado con ese correo.");
        }
        if (usuarios.existsByRun(run)) {
            throw new ConflictoException("Ya existe un usuario registrado con ese RUN.");
        }

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        usuario.setRegion(datos.region().trim());
        usuario.setComuna(datos.comuna().trim());
        usuario.setDireccion(datos.direccion().trim());
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);
        return crearRespuesta(usuarios.save(usuario));
    }

    /** Valida correo y contraseña. Ante cualquier fallo responde 401 con el mismo mensaje. */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest datos) {
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(datos.email().trim(), datos.password()));
        Usuario usuario = usuarios.findByEmailIgnoreCase(autenticacion.getName())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        return crearRespuesta(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .map(UsuarioResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }

    private void validarDominio(String email) {
        String dominio = email.substring(email.lastIndexOf('@') + 1);
        if (!DOMINIOS_PERMITIDOS.contains(dominio)) {
            throw new ReglaNegocioException("Solo se aceptan correos @duoc.cl, @profesor.duoc.cl o @gmail.com.");
        }
    }

    private void validarEdad(LocalDate nacimiento) {
        int edad = Period.between(nacimiento, LocalDate.now(reloj)).getYears();
        if (edad < EDAD_MINIMA) {
            throw new ReglaNegocioException("Debes ser mayor de 18 años para registrarte.");
        }
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        String token = jwtService.generarToken(usuario);
        return AuthResponse.de(token, jwtService.getExpiracionEnSegundos(), UsuarioResponse.desde(usuario));
    }
}
