package cl.levelup.backend.service;

import cl.levelup.backend.domain.Noticia;
import cl.levelup.backend.dto.NoticiaRequest;
import cl.levelup.backend.dto.NoticiaResponse;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.repository.NoticiaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoticiaService {

    private final NoticiaRepository noticias;

    public NoticiaService(NoticiaRepository noticias) {
        this.noticias = noticias;
    }

    @Transactional(readOnly = true)
    public List<NoticiaResponse> listar() {
        return noticias.findAllByOrderByIdAsc().stream().map(NoticiaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public NoticiaResponse obtener(Long id) {
        return NoticiaResponse.desde(buscar(id));
    }

    @Transactional
    public NoticiaResponse crear(NoticiaRequest datos) {
        Noticia noticia = new Noticia();
        aplicar(noticia, datos);
        return NoticiaResponse.desde(noticias.save(noticia));
    }

    @Transactional
    public NoticiaResponse actualizar(Long id, NoticiaRequest datos) {
        Noticia noticia = buscar(id);
        aplicar(noticia, datos);
        return NoticiaResponse.desde(noticias.save(noticia));
    }

    @Transactional
    public void eliminar(Long id) {
        noticias.delete(buscar(id));
    }

    private Noticia buscar(Long id) {
        return noticias.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una noticia con id " + id + "."));
    }

    private void aplicar(Noticia noticia, NoticiaRequest datos) {
        noticia.setTitulo(datos.titulo().trim());
        noticia.setDescripcion(datos.descripcion().trim());
        noticia.setImagen(datos.imagen() == null || datos.imagen().isBlank() ? null : datos.imagen().trim());
    }
}
