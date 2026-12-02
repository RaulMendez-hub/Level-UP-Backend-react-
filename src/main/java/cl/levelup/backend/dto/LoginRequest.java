package cl.levelup.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin@levelup.cl")
        @NotBlank(message = "Ingresa tu correo electrónico.") String email,
        @Schema(example = "admin1234")
        @NotBlank(message = "Ingresa tu contraseña.") String password) {
}
