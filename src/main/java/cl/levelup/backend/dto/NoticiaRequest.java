package cl.levelup.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoticiaRequest(
        @NotBlank(message = "El título es obligatorio.")
        @Size(max = 200, message = "El título no puede superar los 200 caracteres.")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres.")
        String descripcion,

        @Size(max = 500, message = "La ruta de la imagen es demasiado larga.")
        String imagen) {
}
