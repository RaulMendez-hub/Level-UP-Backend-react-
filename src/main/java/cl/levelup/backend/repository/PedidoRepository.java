package cl.levelup.backend.repository;

import cl.levelup.backend.domain.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Override
    @EntityGraph(attributePaths = {"items", "usuario"})
    Optional<Pedido> findById(Long id);

    @EntityGraph(attributePaths = {"items", "usuario"})
    List<Pedido> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"items", "usuario"})
    List<Pedido> findByUsuarioIdOrderByIdDesc(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);
}
