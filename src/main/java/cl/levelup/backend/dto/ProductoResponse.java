package cl.levelup.backend.dto;

import cl.levelup.backend.domain.Producto;

public record ProductoResponse(
        Long id,
        String categoria,
        String nombre,
        String descripcion,
        long precio,
        String imagen) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getCategoria().getClave(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.getImagen());
    }
}
