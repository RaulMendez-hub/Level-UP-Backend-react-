package cl.levelup.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres.")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 3000, message = "La descripción no puede superar los 3000 caracteres.")
        String descripcion,

        @Schema(example = "799990", description = "Precio en pesos chilenos, entero")
        @NotNull(message = "El precio es obligatorio.")
        @Min(value = 0, message = "El precio debe ser un número entero mayor o igual a 0 (en pesos).")
        Long precio,

        @Schema(example = "consolas", description = "Clave de la categoría: consolas, accesorios, computadores, sillas, juegosMesa o merch")
        @NotBlank(message = "La categoría es obligatoria.")
        String categoria,

        @Schema(example = "ps5.webp", description = "Nombre de archivo o URL de la imagen (opcional)")
        @Size(max = 500, message = "La ruta de la imagen es demasiado larga.")
        String imagen) {
}
