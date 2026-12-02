package cl.levelup.backend.api;

import cl.levelup.backend.domain.Categoria;
import cl.levelup.backend.domain.Producto;
import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.repository.CategoriaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import cl.levelup.backend.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de punta a punta (HTTP → seguridad → servicios → base de datos H2) de lo más importante:
 * quién puede hacer qué según su rol.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SeguridadIntegracionTest {

    private static final String CLAVE = "secreto123";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private CategoriaRepository categorias;
    @Autowired
    private ProductoRepository productos;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long productoId;

    @BeforeEach
    void datosDePrueba() {
        crearUsuario("admin@test.cl", Rol.ADMINISTRADOR);
        crearUsuario("vendedor@test.cl", Rol.VENDEDOR);
        crearUsuario("cliente@test.cl", Rol.CLIENTE);
        crearUsuario("otro@test.cl", Rol.CLIENTE);
        crearUsuario("alumna@duoc.cl", Rol.CLIENTE);

        Categoria consolas = categorias.save(new Categoria("consolas", "Consolas"));
        Producto producto = new Producto();
        producto.setNombre("Consola de prueba");
        producto.setDescripcion("Una consola para los tests");
        producto.setPrecio(100_000);
        producto.setImagen("ps5.webp");
        producto.setCategoria(consolas);
        productoId = productos.save(producto).getId();
    }

    // ---------- Rutas públicas ----------

    @Test
    void elCatalogoEsPublico() throws Exception {
        mvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Consola de prueba"))
                .andExpect(jsonPath("$[0].categoria").value("consolas"))
                .andExpect(jsonPath("$[0].precio").value(100_000));
    }

    @Test
    void sePuedeBuscarPorCategoriaYPorTexto() throws Exception {
        mvc.perform(get("/api/v1/productos").param("categoria", "consolas").param("q", "CONSOLA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/v1/productos").param("categoria", "sillas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void elEstadoMuestraQueLaBaseDeDatosEstaConectada() throws Exception {
        mvc.perform(get("/api/v1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("UP"))
                .andExpect(jsonPath("$.conexionBaseDeDatos").value(true));
    }

    @Test
    void swaggerDocumentaLaApiVersionada() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Level-Up Gamer API"))
                .andExpect(jsonPath("$.paths['/api/v1/productos']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/pedidos']").exists());
    }

    // ---------- Autenticación ----------

    @Test
    void elLoginEntregaUnTokenYElTokenSirveParaPedirMisDatos() throws Exception {
        String token = token("cliente@test.cl");

        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@test.cl"))
                .andExpect(jsonPath("$.rol").value("cliente"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void unaClaveIncorrectaDa401() throws Exception {
        mvc.perform(json(post("/api/v1/auth/login"), Map.of("email", "cliente@test.cl", "password", "incorrecta")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void unaRutaProtegidaSinTokenDa401() throws Exception {
        mvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(not(emptyOrNullString())));
    }

    @Test
    void unTokenInvalidoDa401() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer esto.no.es-un-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elRegistroCreaUnClienteYEntregaToken() throws Exception {
        Map<String, Object> registro = Map.of(
                "run", "190110222",
                "nombre", "Nueva",
                "apellidos", "Usuaria",
                "fechaNacimiento", "1995-03-20",
                "email", "nueva@gmail.com",
                "password", "secreto1",
                "region", "Metropolitana de Santiago",
                "comuna", "San Bernardo",
                "direccion", "Calle 1 #123");

        mvc.perform(json(post("/api/v1/auth/registro"), registro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.usuario.rol").value("cliente"))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());
    }

    @Test
    void elRegistroValidaLosDatosYEntregaUnDetallePorCampo() throws Exception {
        mvc.perform(json(post("/api/v1/auth/registro"), Map.of("email", "no-es-correo", "password", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email").exists())
                .andExpect(jsonPath("$.errores.password").exists())
                .andExpect(jsonPath("$.errores.run").exists());
    }

    // ---------- Permisos por rol ----------

    @Test
    void soloElAdministradorCreaProductos() throws Exception {
        Map<String, Object> producto = Map.of("nombre", "Silla nueva", "descripcion", "Cómoda", "precio", 50_000,
                "categoria", "consolas");

        mvc.perform(json(post("/api/v1/productos"), producto))
                .andExpect(status().isUnauthorized());
        mvc.perform(autenticado(json(post("/api/v1/productos"), producto), "cliente@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(json(post("/api/v1/productos"), producto), "vendedor@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(json(post("/api/v1/productos"), producto), "admin@test.cl"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Silla nueva"));
    }

    @Test
    void elVendedorNoPuedeEditarNiEliminarProductos() throws Exception {
        Map<String, Object> cambios = Map.of("nombre", "Otro", "descripcion", "Otra", "precio", 1, "categoria", "consolas");

        mvc.perform(autenticado(json(put("/api/v1/productos/" + productoId), cambios), "vendedor@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(delete("/api/v1/productos/" + productoId), "vendedor@test.cl"))
                .andExpect(status().isForbidden());
        // ...pero sí puede ver la lista y el detalle
        mvc.perform(autenticado(get("/api/v1/productos/" + productoId), "vendedor@test.cl"))
                .andExpect(status().isOk());
    }

    @Test
    void elAdministradorEditaYEliminaProductos() throws Exception {
        Map<String, Object> cambios = Map.of("nombre", "Renombrada", "descripcion", "Nueva descripción",
                "precio", 120_000, "categoria", "consolas");

        mvc.perform(autenticado(json(put("/api/v1/productos/" + productoId), cambios), "admin@test.cl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Renombrada"))
                .andExpect(jsonPath("$.precio").value(120_000));
        mvc.perform(autenticado(delete("/api/v1/productos/" + productoId), "admin@test.cl"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/" + productoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void laValidacionDeProductosDevuelve400ConElDetalle() throws Exception {
        Map<String, Object> invalido = Map.of("nombre", " ", "descripcion", "x", "precio", -5, "categoria", "consolas");

        mvc.perform(autenticado(json(post("/api/v1/productos"), invalido), "admin@test.cl"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.precio").exists());
    }

    @Test
    void laListaDePedidosEsSoloParaAdministradorYVendedor() throws Exception {
        mvc.perform(get("/api/v1/pedidos")).andExpect(status().isUnauthorized());
        mvc.perform(autenticado(get("/api/v1/pedidos"), "cliente@test.cl")).andExpect(status().isForbidden());
        mvc.perform(autenticado(get("/api/v1/pedidos"), "vendedor@test.cl")).andExpect(status().isOk());
        mvc.perform(autenticado(get("/api/v1/pedidos"), "admin@test.cl")).andExpect(status().isOk());
    }

    @Test
    void elVendedorNoPuedeCrearPedidosNiGestionarUsuarios() throws Exception {
        mvc.perform(autenticado(json(post("/api/v1/pedidos"), pedido(1)), "vendedor@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(get("/api/v1/usuarios"), "vendedor@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(get("/api/v1/usuarios"), "cliente@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(get("/api/v1/usuarios"), "admin@test.cl"))
                .andExpect(status().isOk());
    }

    // ---------- Flujo de compra ----------

    @Test
    void unClienteCompraYSoloElYElPersonalVenElPedido() throws Exception {
        MvcResult creado = mvc.perform(autenticado(json(post("/api/v1/pedidos"), pedido(2)), "cliente@test.cl"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("recibido"))
                .andExpect(jsonPath("$.subtotal").value(200_000))
                .andExpect(jsonPath("$.descuento").value(0))
                .andExpect(jsonPath("$.total").value(200_000))
                .andExpect(jsonPath("$.items[0].nombre").value("Consola de prueba"))
                .andReturn();
        long id = mapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(autenticado(get("/api/v1/pedidos/mis-pedidos"), "cliente@test.cl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(autenticado(get("/api/v1/pedidos/" + id), "vendedor@test.cl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioEmail").value("cliente@test.cl"));
        mvc.perform(autenticado(get("/api/v1/pedidos/" + id), "otro@test.cl"))
                .andExpect(status().isNotFound());
    }

    @Test
    void conCorreoDuocElPedidoTieneUn20PorCientoDeDescuento() throws Exception {
        mvc.perform(autenticado(json(post("/api/v1/pedidos"), pedido(1)), "alumna@duoc.cl"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(100_000))
                .andExpect(jsonPath("$.descuento").value(20_000))
                .andExpect(jsonPath("$.total").value(80_000));
    }

    @Test
    void soloElAdministradorCambiaElEstadoYSoloPorTransicionesValidas() throws Exception {
        MvcResult creado = mvc.perform(autenticado(json(post("/api/v1/pedidos"), pedido(1)), "cliente@test.cl"))
                .andExpect(status().isCreated()).andReturn();
        long id = mapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();
        String ruta = "/api/v1/pedidos/" + id + "/estado";

        mvc.perform(autenticado(json(patch(ruta), Map.of("estado", "preparando")), "vendedor@test.cl"))
                .andExpect(status().isForbidden());
        mvc.perform(autenticado(json(patch(ruta), Map.of("estado", "entregado")), "admin@test.cl"))
                .andExpect(status().isBadRequest());
        mvc.perform(autenticado(json(patch(ruta), Map.of("estado", "preparando")), "admin@test.cl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("preparando"));
    }

    @Test
    void unPedidoConUnProductoInexistenteDa400() throws Exception {
        Map<String, Object> pedido = Map.of(
                "items", List.of(Map.of("productoId", 9999, "cantidad", 1)),
                "entrega", entrega());

        mvc.perform(autenticado(json(post("/api/v1/pedidos"), pedido), "cliente@test.cl"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Ayudas ----------

    private void crearUsuario(String email, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre("Usuario " + rol.getValor());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(CLAVE));
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuarios.save(usuario);
    }

    private String token(String email) throws Exception {
        MvcResult resultado = mvc.perform(json(post("/api/v1/auth/login"), Map.of("email", email, "password", CLAVE)))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(resultado.getResponse().getContentAsString()).get("token").asText();
    }

    private MockHttpServletRequestBuilder autenticado(MockHttpServletRequestBuilder peticion, String email) throws Exception {
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token(email));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, Object cuerpo) throws Exception {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(cuerpo));
    }

    private Map<String, Object> pedido(int cantidad) {
        return Map.of(
                "items", List.of(Map.of("productoId", productoId, "cantidad", cantidad)),
                "entrega", entrega());
    }

    private static Map<String, Object> entrega() {
        return Map.of(
                "nombre", "Ana Pérez",
                "email", "ana@gmail.com",
                "telefono", "+56 9 1234 5678",
                "region", "Metropolitana de Santiago",
                "comuna", "San Bernardo",
                "calle", "Calle Falsa",
                "numero", "123");
    }
}
