package cl.levelup.backend.config;

import cl.levelup.backend.domain.Categoria;
import cl.levelup.backend.domain.Evento;
import cl.levelup.backend.domain.Noticia;
import cl.levelup.backend.domain.Producto;
import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.repository.CategoriaRepository;
import cl.levelup.backend.repository.EventoRepository;
import cl.levelup.backend.repository.NoticiaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import cl.levelup.backend.repository.UsuarioRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Carga datos de ejemplo al arrancar (los mismos que tenía el frontend en BaseDeDatos.js).
 * Se desactiva con SEED_ENABLED=false. Los catálogos solo se cargan la primera vez (cuando no hay categorías);
 * los usuarios de prueba se crean si no existen.
 *
 * ATENCIÓN: las contraseñas de prueba son públicas; en producción usar SEED_ENABLED=false y crear el
 * administrador real a mano.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final EventoRepository eventos;
    private final NoticiaRepository noticias;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper mapper;

    public DataInitializer(CategoriaRepository categorias,
                           ProductoRepository productos,
                           EventoRepository eventos,
                           NoticiaRepository noticias,
                           UsuarioRepository usuarios,
                           PasswordEncoder passwordEncoder,
                           ObjectMapper mapper) {
        this.categorias = categorias;
        this.productos = productos;
        this.eventos = eventos;
        this.noticias = noticias;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (categorias.count() == 0) {
            Map<String, Categoria> categoriasPorClave = sembrarCategorias();
            sembrarProductos(categoriasPorClave);
            sembrarEventos();
            sembrarNoticias();
            log.info("Datos de ejemplo cargados (categorías, productos, eventos y noticias).");
        }
        sembrarUsuarios();
    }

    private Map<String, Categoria> sembrarCategorias() {
        Map<String, Categoria> resultado = new LinkedHashMap<>();
        List<Categoria> lista = List.of(
                new Categoria("consolas", "Consolas"),
                new Categoria("accesorios", "Accesorios"),
                new Categoria("computadores", "Computadores Gamer"),
                new Categoria("sillas", "Sillas Gamer"),
                new Categoria("juegosMesa", "Juegos de mesa"),
                new Categoria("merch", "Merch"));
        for (Categoria categoria : categorias.saveAll(lista)) {
            resultado.put(categoria.getClave(), categoria);
        }
        return resultado;
    }

    private void sembrarProductos(Map<String, Categoria> categoriasPorClave) throws IOException {
        for (ProductoSeed semilla : leer("seed/productos.json", new TypeReference<List<ProductoSeed>>() { })) {
            Producto producto = new Producto();
            producto.setCategoria(categoriasPorClave.get(semilla.categoria()));
            producto.setNombre(semilla.nombre());
            producto.setDescripcion(semilla.descripcion());
            producto.setPrecio(semilla.precio());
            producto.setImagen(semilla.imagen());
            productos.save(producto);
        }
    }

    private void sembrarEventos() throws IOException {
        for (EventoSeed semilla : leer("seed/eventos.json", new TypeReference<List<EventoSeed>>() { })) {
            Evento evento = new Evento();
            evento.setNombre(semilla.nombre());
            evento.setDescripcion(semilla.descripcion());
            evento.setFechaInicio(semilla.fechaInicio());
            evento.setFechaFin(semilla.fechaFin());
            evento.setFechaTexto(semilla.fechaTexto());
            evento.setLugar(semilla.lugar());
            evento.setUrlUbicacion(semilla.urlUbicacion());
            evento.setImagen(semilla.imagen());
            eventos.save(evento);
        }
    }

    private void sembrarNoticias() throws IOException {
        for (NoticiaSeed semilla : leer("seed/noticias.json", new TypeReference<List<NoticiaSeed>>() { })) {
            Noticia noticia = new Noticia();
            noticia.setTitulo(semilla.titulo());
            noticia.setDescripcion(semilla.descripcion());
            noticia.setImagen(semilla.imagen());
            noticias.save(noticia);
        }
    }

    private void sembrarUsuarios() {
        crearUsuarioSiFalta("Administrador", "admin@levelup.cl", "admin1234", Rol.ADMINISTRADOR);
        crearUsuarioSiFalta("Vendedor de prueba", "vendedor@levelup.cl", "vendedor1234", Rol.VENDEDOR);
        crearUsuarioSiFalta("Cliente de prueba", "cliente@levelup.cl", "cliente1234", Rol.CLIENTE);
    }

    private void crearUsuarioSiFalta(String nombre, String email, String password, Rol rol) {
        if (usuarios.existsByEmailIgnoreCase(email)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuarios.save(usuario);
        log.info("Usuario de prueba creado: {} ({})", email, rol.getValor());
    }

    private <T> List<T> leer(String ruta, TypeReference<List<T>> tipo) throws IOException {
        try (InputStream entrada = new ClassPathResource(ruta).getInputStream()) {
            return mapper.readValue(entrada, tipo);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ProductoSeed(String categoria, String nombre, String descripcion, long precio, String imagen) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record EventoSeed(String nombre, String descripcion, LocalDate fechaInicio, LocalDate fechaFin,
                      String fechaTexto, String lugar, String urlUbicacion, String imagen) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record NoticiaSeed(String titulo, String descripcion, String imagen) {
    }
}
