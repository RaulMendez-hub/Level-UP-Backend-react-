package cl.levelup.backend.dto;

import cl.levelup.backend.domain.EstadoPedido;
import cl.levelup.backend.domain.Pedido;

import java.time.Instant;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long usuarioId,
        String usuarioEmail,
        Instant fecha,
        EstadoPedido estado,
        List<ItemPedidoResponse> items,
        long subtotal,
        long descuento,
        long total,
        DatosEntregaDto entrega) {

    public static PedidoResponse desde(Pedido p) {
        return new PedidoResponse(
                p.getId(),
                p.getUsuario().getId(),
                p.getUsuario().getEmail(),
                p.getFecha(),
                p.getEstado(),
                p.getItems().stream().map(ItemPedidoResponse::desde).toList(),
                p.getSubtotal(),
                p.getDescuento(),
                p.getTotal(),
                DatosEntregaDto.desde(p.getEntrega()));
    }
}
