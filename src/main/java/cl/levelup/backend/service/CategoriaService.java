package cl.levelup.backend.service;

import cl.levelup.backend.dto.CategoriaResponse;
import cl.levelup.backend.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;

    public CategoriaService(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categorias.findAllByOrderByIdAsc().stream().map(CategoriaResponse::desde).toList();
    }
}
