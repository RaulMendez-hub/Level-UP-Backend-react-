package cl.levelup.backend.dto;

import cl.levelup.backend.domain.EstadoPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(
        @Schema(example = "preparando", description = "recibido, preparando, enviado, entregado o cancelado")
        @NotNull(message = "El estado es obligatorio.") EstadoPedido estado) {
}
