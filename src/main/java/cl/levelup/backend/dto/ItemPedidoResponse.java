package cl.levelup.backend.dto;

import cl.levelup.backend.domain.ItemPedido;

public record ItemPedidoResponse(Long productoId, String nombre, long precio, int cantidad, long subtotal) {

    public static ItemPedidoResponse desde(ItemPedido i) {
        return new ItemPedidoResponse(i.getProductoId(), i.getNombre(), i.getPrecioUnitario(), i.getCantidad(),
                i.getSubtotal());
    }
}
