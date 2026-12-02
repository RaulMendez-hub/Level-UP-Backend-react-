package cl.levelup.backend.dto;

import cl.levelup.backend.domain.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Alta/edición de usuarios por parte del administrador (por ejemplo para crear vendedores).
 * En la edición la contraseña es opcional: si viene vacía se mantiene la actual.
 */
public record UsuarioAdminRequest(
        @NotBlank(message = "Ingresa el nombre.")
        @Size(max = 100, message = "El nombre es demasiado largo.")
        String nombre,

        @Size(max = 100, message = "Los apellidos son demasiado largos.")
        String apellidos,

        @NotBlank(message = "Ingresa el correo electrónico.")
        @Pattern(regexp = Validaciones.EMAIL, message = Validaciones.MSG_EMAIL)
        @Size(max = 150, message = "El correo es demasiado largo.")
        String email,

        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres.")
        String password,

        @NotNull(message = "Selecciona el rol.") Rol rol,

        Boolean activo) {
}
