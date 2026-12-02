package cl.levelup.backend.service;

import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.dto.CambioPasswordRequest;
import cl.levelup.backend.dto.PerfilRequest;
import cl.levelup.backend.dto.UsuarioAdminRequest;
import cl.levelup.backend.dto.UsuarioResponse;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.PedidoRepository;
import cl.levelup.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PedidoRepository pedidos, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- Administración de usuarios (solo ADMINISTRADOR) ----------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAllByOrderByIdAsc().stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioAdminRequest datos) {
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un usuario.");
        }
        String email = normalizar(datos.email());
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe un usuario registrado con ese correo.");
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        aplicarDatosBasicos(usuario, datos);
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioAdminRequest datos, String emailSolicitante) {
        Usuario usuario = buscar(id);
        String email = normalizar(datos.email());
        if (usuarios.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictoException("Ya existe un usuario registrado con ese correo.");
        }
        boolean esUnoMismo = usuario.getEmail().equalsIgnoreCase(emailSolicitante);
        boolean quedaActivo = datos.activo() == null || datos.activo();
        if (esUnoMismo && (datos.rol() != Rol.ADMINISTRADOR || !quedaActivo)) {
            throw new ReglaNegocioException("No puedes quitarte el rol de administrador ni desactivar tu propia cuenta.");
        }
        usuario.setEmail(email);
        if (datos.password() != null && !datos.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.password()));
        }
        aplicarDatosBasicos(usuario, datos);
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    @Transactional
    public void eliminar(Long id, String emailSolicitante) {
        Usuario usuario = buscar(id);
        if (usuario.getEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta.");
        }
        if (pedidos.existsByUsuarioId(id)) {
            throw new ConflictoException(
                    "El usuario tiene pedidos registrados: desactívalo en lugar de eliminarlo.");
        }
        usuarios.delete(usuario);
    }

    // ---------- Perfil propio (cualquier usuario autenticado) ----------

    @Transactional
    public UsuarioResponse actualizarPerfil(String emailActual, PerfilRequest datos) {
        Usuario usuario = buscarPorEmail(emailActual);
        String email = normalizar(datos.email());
        if (usuarios.existsByEmailIgnoreCaseAndIdNot(email, usuario.getId())) {
            throw new ConflictoException("Ya existe un usuario registrado con ese correo.");
        }
        usuario.setNombre(datos.nombre().trim());
        usuario.setEmail(email);
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    @Transactional
    public void cambiarPassword(String email, CambioPasswordRequest datos) {
        Usuario usuario = buscarPorEmail(email);
        if (!passwordEncoder.matches(datos.actual(), usuario.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta.");
        }
        usuario.setPassword(passwordEncoder.encode(datos.nueva()));
        usuarios.save(usuario);
    }

    // ---------- Utilidades ----------

    private void aplicarDatosBasicos(Usuario usuario, UsuarioAdminRequest datos) {
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos() == null || datos.apellidos().isBlank() ? null : datos.apellidos().trim());
        usuario.setRol(datos.rol());
        usuario.setActivo(datos.activo() == null || datos.activo());
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con id " + id + "."));
    }

    private Usuario buscarPorEmail(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }

    private static String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
