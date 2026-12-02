package cl.levelup.backend.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

/** Formato único de error de toda la API. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> errores) {

    public static ApiError de(HttpStatus status, String mensaje, String ruta) {
        return de(status, mensaje, ruta, null);
    }

    public static ApiError de(HttpStatus status, String mensaje, String ruta, Map<String, String> errores) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), mensaje, ruta, errores);
    }
}
