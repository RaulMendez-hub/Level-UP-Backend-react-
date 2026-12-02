package cl.levelup.backend.repository;

import cl.levelup.backend.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findAllByOrderByIdAsc();

    List<Producto> findByCategoriaClaveOrderByIdAsc(String clave);

    List<Producto> findByNombreContainingIgnoreCaseOrderByIdAsc(String texto);

    List<Producto> findByCategoriaClaveAndNombreContainingIgnoreCaseOrderByIdAsc(String clave, String texto);
}
