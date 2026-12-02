package cl.levelup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que un usuario puede cambiar de su propio perfil. */
public record PerfilRequest(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(max = 100, message = "El nombre es demasiado largo.")
        String nombre,

        @NotBlank(message = "Ingresa tu correo electrónico.")
        @Pattern(regexp = Validaciones.EMAIL, message = Validaciones.MSG_EMAIL)
        @Size(max = 150, message = "El correo es demasiado largo.")
        String email) {
}
