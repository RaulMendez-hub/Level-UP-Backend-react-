package cl.levelup.backend.dto;

import cl.levelup.backend.domain.Categoria;

public record CategoriaResponse(String clave, String nombre) {

    public static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getClave(), c.getNombre());
    }
}
