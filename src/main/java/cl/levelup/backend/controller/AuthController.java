package cl.levelup.backend.controller;

import cl.levelup.backend.config.OpenApiConfig;
import cl.levelup.backend.dto.AuthResponse;
import cl.levelup.backend.dto.LoginRequest;
import cl.levelup.backend.dto.RegistroRequest;
import cl.levelup.backend.dto.UsuarioResponse;
import cl.levelup.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiRutas.AUTH)
@Tag(name = "Autenticación", description = "Registro, inicio de sesión (JWT) y datos del usuario autenticado")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión",
            description = "Devuelve un token JWT. Usuarios de prueba: admin@levelup.cl / admin1234, "
                    + "vendedor@levelup.cl / vendedor1234 y cliente@levelup.cl / cliente1234.")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente",
            description = "Crea una cuenta con rol cliente y devuelve el token. Solo correos @duoc.cl, "
                    + "@profesor.duoc.cl o @gmail.com, y mayores de 18 años.")
    public AuthResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @GetMapping("/me")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Usuario autenticado", description = "Datos del dueño del token (útil para restaurar la sesión).")
    public UsuarioResponse me(Authentication autenticacion) {
        return authService.perfil(autenticacion.getName());
    }
}
