package cl.levelup.backend.repository;

import cl.levelup.backend.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByClave(String clave);

    List<Categoria> findAllByOrderByIdAsc();
}
