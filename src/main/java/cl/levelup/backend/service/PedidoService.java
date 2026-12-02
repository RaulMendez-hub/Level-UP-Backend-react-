package cl.levelup.backend.service;

import cl.levelup.backend.domain.EstadoPedido;
import cl.levelup.backend.domain.ItemPedido;
import cl.levelup.backend.domain.Pedido;
import cl.levelup.backend.domain.Producto;
import cl.levelup.backend.domain.Regiones;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.dto.ItemPedidoRequest;
import cl.levelup.backend.dto.PedidoRequest;
import cl.levelup.backend.dto.PedidoResponse;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.PedidoRepository;
import cl.levelup.backend.repository.ProductoRepository;
import cl.levelup.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Lógica de negocio de las compras. Reglas principales:
 * <ul>
 *   <li>El precio, el descuento y el total los calcula el servidor; nunca se confía en los montos del cliente.</li>
 *   <li>Cada línea guarda el nombre y precio del producto al momento de la compra.</li>
 *   <li>Máximo {@value #MAX_UNIDADES_POR_PRODUCTO} unidades de un mismo producto por pedido.</li>
 *   <li>El estado solo avanza por las transiciones de {@link EstadoPedido#puedePasarA(EstadoPedido)}.</li>
 * </ul>
 */
@Service
public class PedidoService {

    static final int MAX_UNIDADES_POR_PRODUCTO = 100;

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PoliticaDescuento politicaDescuento;
    private final Clock reloj;

    public PedidoService(PedidoRepository pedidos,
                         ProductoRepository productos,
                         UsuarioRepository usuarios,
                         PoliticaDescuento politicaDescuento,
                         Clock reloj) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.usuarios = usuarios;
        this.politicaDescuento = politicaDescuento;
        this.reloj = reloj;
    }

    @Transactional
    public PedidoResponse crear(String emailUsuario, PedidoRequest solicitud) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));

        if (!Regiones.esValida(solicitud.entrega().region())) {
            throw new ReglaNegocioException("Selecciona la región.");
        }

        Map<Long, Integer> cantidades = consolidar(solicitud.items());
        Map<Long, Producto> productosPorId = productos.findAllById(cantidades.keySet()).stream()
                .collect(Collectors.toMap(Producto::getId, Function.identity()));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(Instant.now(reloj));
        pedido.setEstado(EstadoPedido.RECIBIDO);
        pedido.setEntrega(solicitud.entrega().aEntidad());

        long subtotal = 0;
        for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
            Producto producto = productosPorId.get(linea.getKey());
            if (producto == null) {
                throw new ReglaNegocioException("No existe un producto con id " + linea.getKey() + ".");
            }
            ItemPedido item = new ItemPedido();
            item.setProductoId(producto.getId());
            item.setNombre(producto.getNombre());
            item.setPrecioUnitario(producto.getPrecio());
            item.setCantidad(linea.getValue());
            item.setSubtotal(producto.getPrecio() * linea.getValue());
            pedido.agregarItem(item);
            subtotal += item.getSubtotal();
        }

        long descuento = politicaDescuento.calcularDescuento(subtotal, usuario.getEmail());
        pedido.setSubtotal(subtotal);
        pedido.setDescuento(descuento);
        pedido.setTotal(subtotal - descuento);

        return PedidoResponse.desde(pedidos.save(pedido));
    }

    /** Todos los pedidos, el más reciente primero (vista de administrador y vendedor). */
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidos.findAllByOrderByIdDesc().stream().map(PedidoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarDeUsuario(String emailUsuario) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        return pedidos.findByUsuarioIdOrderByIdDesc(usuario.getId()).stream().map(PedidoResponse::desde).toList();
    }

    /**
     * Detalle de un pedido. Un cliente solo puede ver los suyos; para los demás recibe "no encontrado"
     * (así no se revela qué números de pedido existen).
     */
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, String emailSolicitante, boolean puedeVerTodos) {
        Pedido pedido = pedidos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un pedido con id " + id + "."));
        boolean esSuyo = pedido.getUsuario().getEmail().equalsIgnoreCase(emailSolicitante);
        if (!puedeVerTodos && !esSuyo) {
            throw new RecursoNoEncontradoException("No existe un pedido con id " + id + ".");
        }
        return PedidoResponse.desde(pedido);
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un pedido con id " + id + "."));
        EstadoPedido actual = pedido.getEstado();
        if (!actual.puedePasarA(nuevoEstado)) {
            throw new ReglaNegocioException("No se puede cambiar un pedido de \"" + actual.getValor()
                    + "\" a \"" + nuevoEstado.getValor() + "\".");
        }
        pedido.setEstado(nuevoEstado);
        return PedidoResponse.desde(pedidos.save(pedido));
    }

    /** Suma las líneas repetidas de un mismo producto y valida el máximo por producto. */
    private Map<Long, Integer> consolidar(List<ItemPedidoRequest> items) {
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemPedidoRequest item : items) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }
        cantidades.forEach((productoId, cantidad) -> {
            if (cantidad > MAX_UNIDADES_POR_PRODUCTO || cantidad < 1) {
                throw new ReglaNegocioException("Solo puedes comprar hasta " + MAX_UNIDADES_POR_PRODUCTO
                        + " unidades de un mismo producto (producto " + productoId + ").");
            }
        });
        return cantidades;
    }
}
