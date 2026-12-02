package cl.levelup.backend.security;

import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.domain.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRETO = "una-clave-de-prueba-suficientemente-larga-123456";

    private final Clock reloj = Clock.systemUTC();

    @Test
    void generaUnTokenQueSePuedeLeerDeVuelta() {
        JwtService jwt = new JwtService(SECRETO, 60, reloj);

        String token = jwt.generarToken(usuario());
        Claims claims = jwt.leerClaims(token);

        assertEquals(7L, jwt.extraerUsuarioId(claims));
        assertEquals("ana@gmail.com", claims.get("email", String.class));
        assertEquals("vendedor", claims.get("rol", String.class));
        assertEquals(3600, jwt.getExpiracionEnSegundos());
    }

    @Test
    void rechazaUnTokenAlterado() {
        JwtService jwt = new JwtService(SECRETO, 60, reloj);
        String[] partes = jwt.generarToken(usuario()).split("\\.");
        // Se toca el contenido (payload) sin volver a firmar: la firma ya no coincide.
        String alterado = partes[0] + "." + partes[1] + "x." + partes[2];

        assertThrows(JwtException.class, () -> jwt.leerClaims(alterado));
    }

    @Test
    void rechazaUnTokenFirmadoConOtraClave() {
        String token = new JwtService(SECRETO, 60, reloj).generarToken(usuario());
        JwtService otroServidor = new JwtService("otra-clave-distinta-igualmente-larga-987654321", 60, reloj);

        assertThrows(JwtException.class, () -> otroServidor.leerClaims(token));
    }

    @Test
    void rechazaUnTokenVencido() {
        JwtService jwt = new JwtService(SECRETO, -1, reloj);
        String token = jwt.generarToken(usuario());

        assertThrows(JwtException.class, () -> jwt.leerClaims(token));
    }

    @Test
    void rechazaTextoQueNoEsUnToken() {
        JwtService jwt = new JwtService(SECRETO, 60, reloj);

        assertThrows(JwtException.class, () -> jwt.leerClaims("esto-no-es-un-jwt"));
    }

    @Test
    void exigeUnSecretoDeAlMenos32Caracteres() {
        assertThrows(IllegalStateException.class, () -> new JwtService("corto", 60, reloj));
    }

    private static Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setEmail("ana@gmail.com");
        usuario.setRol(Rol.VENDEDOR);
        return usuario;
    }
}
