package cl.levelup.backend.security;

import cl.levelup.backend.domain.Usuario;
import cl.levelup.backend.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Carga usuarios desde la base de datos para el login (por correo) y para validar tokens (por id). */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario " + email));
        return convertir(usuario);
    }

    public UserDetails cargarPorId(Long id) throws UsernameNotFoundException {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario con id " + id));
        return convertir(usuario);
    }

    private UserDetails convertir(Usuario usuario) {
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .authorities(usuario.getRol().getAuthority())
                .disabled(!usuario.isActivo())
                .build();
    }
}
