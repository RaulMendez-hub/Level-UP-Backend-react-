package cl.levelup.backend.security;

import cl.levelup.backend.domain.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * Crea y valida los tokens JWT (firmados con HMAC-SHA).
 * El "subject" del token es el id del usuario, así el token sigue siendo válido si el usuario cambia su correo.
 */
@Service
public class JwtService {

    private static final int LARGO_MINIMO_SECRETO = 32;

    private final SecretKey clave;
    private final long minutosExpiracion;
    private final Clock reloj;

    public JwtService(@Value("${app.jwt.secret}") String secreto,
                      @Value("${app.jwt.expiration-minutes}") long minutosExpiracion,
                      Clock reloj) {
        byte[] bytes = secreto == null ? new byte[0] : secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < LARGO_MINIMO_SECRETO) {
            throw new IllegalStateException(
                    "app.jwt.secret (variable JWT_SECRET) debe tener al menos " + LARGO_MINIMO_SECRETO + " caracteres.");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.minutosExpiracion = minutosExpiracion;
        this.reloj = reloj;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = reloj.instant();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("rol", usuario.getRol().getValor())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(minutosExpiracion, ChronoUnit.MINUTES)))
                .signWith(clave)
                .compact();
    }

    /**
     * Verifica firma y vencimiento y devuelve el contenido del token.
     *
     * @throws JwtException si el token está mal formado, fue alterado o ya venció
     */
    public Claims leerClaims(String token) {
        return Jwts.parser()
                .clock(() -> Date.from(reloj.instant()))
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long extraerUsuarioId(Claims claims) {
        try {
            return Long.valueOf(claims.getSubject());
        } catch (NumberFormatException ex) {
            throw new JwtException("El token no contiene un usuario válido.", ex);
        }
    }

    public long getExpiracionEnSegundos() {
        return minutosExpiracion * 60;
    }
}
