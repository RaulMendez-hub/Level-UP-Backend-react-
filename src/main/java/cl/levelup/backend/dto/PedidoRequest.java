package cl.levelup.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Compra: el frontend envía solo qué productos y cuántas unidades; los precios, descuentos y el total
 * se calculan siempre en el servidor.
 */
public record PedidoRequest(
        @NotEmpty(message = "El pedido debe tener al menos un producto.")
        List<@NotNull(message = "Hay un producto vacío en el pedido.") @Valid ItemPedidoRequest> items,

        @NotNull(message = "Faltan los datos de entrega.")
        @Valid
        DatosEntregaDto entrega) {
}
