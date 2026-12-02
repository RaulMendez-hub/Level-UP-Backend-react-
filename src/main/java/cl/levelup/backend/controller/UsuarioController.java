package cl.levelup.backend.controller;

import cl.levelup.backend.config.OpenApiConfig;
import cl.levelup.backend.dto.CambioPasswordRequest;
import cl.levelup.backend.dto.PerfilRequest;
import cl.levelup.backend.dto.UsuarioAdminRequest;
import cl.levelup.backend.dto.UsuarioResponse;
import cl.levelup.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiRutas.USUARIOS)
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
@Tag(name = "Usuarios", description = "Administración de usuarios (solo administrador) y perfil propio (/me)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ----- Perfil propio -----

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Actualizar mi perfil", description = "Nombre y correo del usuario autenticado.")
    public UsuarioResponse actualizarPerfil(@Valid @RequestBody PerfilRequest datos, Authentication autenticacion) {
        return usuarioService.actualizarPerfil(autenticacion.getName(), datos);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cambiar mi contraseña")
    public void cambiarPassword(@Valid @RequestBody CambioPasswordRequest datos, Authentication autenticacion) {
        usuarioService.cambiarPassword(autenticacion.getName(), datos);
    }

    // ----- Administración (solo ADMINISTRADOR) -----

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar usuarios (administrador)")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Detalle de un usuario (administrador)")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crear un usuario con cualquier rol (administrador)",
            description = "Así se dan de alta los vendedores y otros administradores.")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioAdminRequest datos) {
        return usuarioService.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Editar un usuario (administrador)",
            description = "Si no se envía contraseña, se mantiene la actual.")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioAdminRequest datos,
                                      Authentication autenticacion) {
        return usuarioService.actualizar(id, datos, autenticacion.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Eliminar un usuario (administrador)",
            description = "No se puede eliminar a uno mismo ni a quien tenga pedidos (desactívalo).")
    public void eliminar(@PathVariable Long id, Authentication autenticacion) {
        usuarioService.eliminar(id, autenticacion.getName());
    }
}
