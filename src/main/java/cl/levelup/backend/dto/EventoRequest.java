package cl.levelup.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EventoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres.")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres.")
        String descripcion,

        @Schema(example = "2026-10-02")
        @NotNull(message = "La fecha de inicio es obligatoria (AAAA-MM-DD).")
        LocalDate fechaInicio,

        @Schema(example = "2026-10-04")
        @NotNull(message = "La fecha de término es obligatoria (AAAA-MM-DD).")
        LocalDate fechaFin,

        @Size(max = 120, message = "El texto de la fecha es demasiado largo.")
        String fechaTexto,

        @NotBlank(message = "El lugar es obligatorio.")
        @Size(max = 200, message = "El lugar no puede superar los 200 caracteres.")
        String lugar,

        @Size(max = 500, message = "La URL de ubicación es demasiado larga.")
        String urlUbicacion,

        @Size(max = 500, message = "La ruta de la imagen es demasiado larga.")
        String imagen) {
}
