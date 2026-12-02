package cl.levelup.backend.dto;

/** Respuesta de login/registro: el token JWT se envía luego como "Authorization: Bearer &lt;token&gt;". */
public record AuthResponse(String token, String tipo, long expiraEnSegundos, UsuarioResponse usuario) {

    public static AuthResponse de(String token, long expiraEnSegundos, UsuarioResponse usuario) {
        return new AuthResponse(token, "Bearer", expiraEnSegundos, usuario);
    }
}
