package cl.levelup.backend.dto;

import cl.levelup.backend.domain.Noticia;

public record NoticiaResponse(Long id, String titulo, String descripcion, String imagen) {

    public static NoticiaResponse desde(Noticia n) {
        return new NoticiaResponse(n.getId(), n.getTitulo(), n.getDescripcion(), n.getImagen());
    }
}
