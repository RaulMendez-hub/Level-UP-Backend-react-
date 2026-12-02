package cl.levelup.backend.dto;

import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;

/** Datos públicos de un usuario: nunca incluye la contraseña. */
public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String email,
        Rol rol,
        String region,
        String comuna,
        String direccion,
        boolean activo) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getEmail(),
                u.getRol(), u.getRegion(), u.getComuna(), u.getDireccion(), u.isActivo());
    }
}
