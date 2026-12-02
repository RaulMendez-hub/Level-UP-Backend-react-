package cl.levelup.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** 401: la ruta exige sesión y no llegó un token válido. */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ErrorResponseWriter escritor;

    public RestAuthenticationEntryPoint(ErrorResponseWriter escritor) {
        this.escritor = escritor;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        escritor.escribir(request, response, HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesión: el token falta, es inválido o está vencido.");
    }
}
