package cl.levelup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioPasswordRequest(
        @NotBlank(message = "Ingresa tu contraseña actual.") String actual,
        @NotBlank(message = "Ingresa la nueva contraseña.")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres.")
        String nueva) {
}
