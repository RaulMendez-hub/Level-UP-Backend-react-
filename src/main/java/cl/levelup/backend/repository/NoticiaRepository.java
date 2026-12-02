package cl.levelup.backend.repository;

import cl.levelup.backend.domain.Noticia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticiaRepository extends JpaRepository<Noticia, Long> {

    List<Noticia> findAllByOrderByIdAsc();
}
