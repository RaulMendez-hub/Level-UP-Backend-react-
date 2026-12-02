package cl.levelup.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegistroRequest(
        @Schema(example = "190110222", description = "Sin puntos ni guion, 7 a 9 caracteres")
        @NotBlank(message = "Ingresa tu RUN.")
        @Pattern(regexp = Validaciones.RUN, message = "El RUN debe tener entre 7 y 9 caracteres, sin puntos ni guion.")
        String run,

        @NotBlank(message = "Ingresa tu nombre.")
        @Size(max = 100, message = "El nombre es demasiado largo.")
        String nombre,

        @NotBlank(message = "Ingresa tus apellidos.")
        @Size(max = 100, message = "Los apellidos son demasiado largos.")
        String apellidos,

        @Schema(example = "2000-05-17")
        @NotNull(message = "Ingresa tu fecha de nacimiento.")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
        LocalDate fechaNacimiento,

        @Schema(example = "nombre@duoc.cl")
        @NotBlank(message = "Ingresa tu correo electrónico.")
        @Pattern(regexp = Validaciones.EMAIL, message = Validaciones.MSG_EMAIL)
        @Size(max = 150, message = "El correo es demasiado largo.")
        String email,

        @NotBlank(message = "Ingresa una contraseña.")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres.")
        String password,

        @NotBlank(message = "Selecciona una región.") String region,
        @NotBlank(message = "Ingresa tu comuna.") String comuna,
        @NotBlank(message = "Ingresa tu dirección.")
        @Size(max = 200, message = "La dirección es demasiado larga.")
        String direccion) {
}
