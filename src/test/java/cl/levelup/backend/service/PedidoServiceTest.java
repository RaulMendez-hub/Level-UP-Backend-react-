package cl.levelup.backend.service;

import cl.levelup.backend.domain.DatosEntrega;
import cl.levelup.backend.domain.EstadoPedido;
import cl.levelup.backend.domain.Pedido;
import cl.levelup.backend.domain.Producto;
import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.dto.DatosEntregaDto;
import cl.levelup.backend.dto.ItemPedidoRequest;
import cl.levelup.backend.dto.PedidoRequest;
import cl.levelup.backend.dto.PedidoResponse;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.PedidoRepository;
import cl.levelup.backend.repository.ProductoRepository;
import cl.levelup.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final Instant AHORA = Instant.parse("2026-11-29T15:00:00Z");

    @Mock
    private PedidoRepository pedidos;
    @Mock
    private ProductoRepository productos;
    @Mock
    private UsuarioRepository usuarios;

    private PedidoService servicio;

    @BeforeEach
    void preparar() {
        Clock reloj = Clock.fixed(AHORA, ZoneId.of("America/Santiago"));
        servicio = new PedidoService(pedidos, productos, usuarios, new PoliticaDescuento(), reloj);
    }

    // ---------- crear ----------

    @Test
    void calculaSubtotalYTotalConLosPreciosDelServidor() {
        dadoUnUsuario(1L, "cliente@gmail.com");
        dadosLosProductos(producto(1L, "Teclado", 10_000), producto(2L, "Mouse", 5_000));
        when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse respuesta = servicio.crear("cliente@gmail.com",
                solicitud(item(1L, 2), item(2L, 1)));

        assertEquals(25_000, respuesta.subtotal());
        assertEquals(0, respuesta.descuento());
        assertEquals(25_000, respuesta.total());
        assertEquals(EstadoPedido.RECIBIDO, respuesta.estado());
        assertEquals(AHORA, respuesta.fecha());
        assertEquals(2, respuesta.items().size());
        assertEquals("Teclado", respuesta.items().get(0).nombre());
        assertEquals(10_000, respuesta.items().get(0).precio());
        assertEquals(20_000, respuesta.items().get(0).subtotal());
    }

    @Test
    void aplicaElDescuentoDuocDel20PorCiento() {
        dadoUnUsuario(2L, "ana@duoc.cl");
        dadosLosProductos(producto(1L, "Notebook", 100_000));
        when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse respuesta = servicio.crear("ana@duoc.cl", solicitud(item(1L, 1)));

        assertEquals(100_000, respuesta.subtotal());
        assertEquals(20_000, respuesta.descuento());
        assertEquals(80_000, respuesta.total());
    }

    @Test
    void sumaLasLineasRepetidasDeUnMismoProducto() {
        dadoUnUsuario(1L, "cliente@gmail.com");
        dadosLosProductos(producto(1L, "Teclado", 10_000));
        when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse respuesta = servicio.crear("cliente@gmail.com", solicitud(item(1L, 2), item(1L, 3)));

        assertEquals(1, respuesta.items().size());
        assertEquals(5, respuesta.items().get(0).cantidad());
        assertEquals(50_000, respuesta.total());
    }

    @Test
    void rechazaUnProductoQueNoExiste() {
        dadoUnUsuario(1L, "cliente@gmail.com");
        when(productos.findAllById(any())).thenReturn(List.of());

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.crear("cliente@gmail.com", solicitud(item(99L, 1))));

        assertTrue(error.getMessage().contains("99"));
        verify(pedidos, never()).save(any());
    }

    @Test
    void rechazaUnaRegionQueNoExiste() {
        dadoUnUsuario(1L, "cliente@gmail.com");
        PedidoRequest solicitud = new PedidoRequest(List.of(item(1L, 1)), entrega("Narnia"));

        assertThrows(ReglaNegocioException.class, () -> servicio.crear("cliente@gmail.com", solicitud));
        verify(pedidos, never()).save(any());
    }

    @Test
    void rechazaMasUnidadesDelMaximoPorProducto() {
        dadoUnUsuario(1L, "cliente@gmail.com");

        assertThrows(ReglaNegocioException.class,
                () -> servicio.crear("cliente@gmail.com", solicitud(item(1L, 60), item(1L, 41))));
        verify(pedidos, never()).save(any());
    }

    @Test
    void falla_siElUsuarioDelTokenYaNoExiste() {
        when(usuarios.findByEmailIgnoreCase("fantasma@gmail.com")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.crear("fantasma@gmail.com", solicitud(item(1L, 1))));
    }

    // ---------- consultar ----------

    @Test
    void unClienteVeSuPedido() {
        Pedido pedido = pedidoDe(usuario(1L, "cliente@gmail.com"));
        when(pedidos.findById(10L)).thenReturn(Optional.of(pedido));

        PedidoResponse respuesta = servicio.obtener(10L, "CLIENTE@gmail.com", false);

        assertEquals("cliente@gmail.com", respuesta.usuarioEmail());
    }

    @Test
    void unClienteNoPuedeVerElPedidoDeOtro() {
        Pedido pedido = pedidoDe(usuario(1L, "cliente@gmail.com"));
        when(pedidos.findById(10L)).thenReturn(Optional.of(pedido));

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtener(10L, "otro@gmail.com", false));
    }

    @Test
    void elPersonalPuedeVerCualquierPedido() {
        Pedido pedido = pedidoDe(usuario(1L, "cliente@gmail.com"));
        when(pedidos.findById(10L)).thenReturn(Optional.of(pedido));

        PedidoResponse respuesta = servicio.obtener(10L, "vendedor@levelup.cl", true);

        assertEquals("cliente@gmail.com", respuesta.usuarioEmail());
    }

    // ---------- estado ----------

    @Test
    void avanzaElEstadoPorUnaTransicionValida() {
        Pedido pedido = pedidoDe(usuario(1L, "cliente@gmail.com"));
        when(pedidos.findById(10L)).thenReturn(Optional.of(pedido));
        when(pedidos.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse respuesta = servicio.cambiarEstado(10L, EstadoPedido.PREPARANDO);

        assertEquals(EstadoPedido.PREPARANDO, respuesta.estado());
    }

    @Test
    void noPermiteSaltarseEstados() {
        Pedido pedido = pedidoDe(usuario(1L, "cliente@gmail.com"));
        when(pedidos.findById(10L)).thenReturn(Optional.of(pedido));

        assertThrows(ReglaNegocioException.class, () -> servicio.cambiarEstado(10L, EstadoPedido.ENTREGADO));
        verify(pedidos, never()).save(any());
    }

    // ---------- ayudas ----------

    private void dadoUnUsuario(Long id, String email) {
        when(usuarios.findByEmailIgnoreCase(email)).thenReturn(Optional.of(usuario(id, email)));
    }

    private void dadosLosProductos(Producto... lista) {
        when(productos.findAllById(any())).thenReturn(List.of(lista));
    }

    private static Usuario usuario(Long id, String email) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setEmail(email);
        usuario.setNombre("Usuario");
        usuario.setRol(Rol.CLIENTE);
        return usuario;
    }

    private static Producto producto(Long id, String nombre, long precio) {
        Producto producto = new Producto();
        ReflectionTestUtils.setField(producto, "id", id);
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        return producto;
    }

    private static ItemPedidoRequest item(Long productoId, int cantidad) {
        return new ItemPedidoRequest(productoId, cantidad);
    }

    private static PedidoRequest solicitud(ItemPedidoRequest... items) {
        return new PedidoRequest(List.of(items), entrega("Metropolitana de Santiago"));
    }

    private static DatosEntregaDto entrega(String region) {
        return new DatosEntregaDto("Ana Pérez", "ana@gmail.com", "+56 9 1234 5678", region,
                "San Bernardo", "Calle Falsa", "123", null, null);
    }

    private static Pedido pedidoDe(Usuario usuario) {
        DatosEntrega entrega = new DatosEntrega();
        entrega.setNombre("Ana");
        entrega.setEmail("ana@gmail.com");
        entrega.setTelefono("+56 9 1234 5678");
        entrega.setRegion("Metropolitana de Santiago");
        entrega.setComuna("San Bernardo");
        entrega.setCalle("Calle Falsa");
        entrega.setNumero("123");

        Pedido pedido = new Pedido();
        ReflectionTestUtils.setField(pedido, "id", 10L);
        pedido.setUsuario(usuario);
        pedido.setFecha(AHORA);
        pedido.setEstado(EstadoPedido.RECIBIDO);
        pedido.setEntrega(entrega);
        return pedido;
    }
}
