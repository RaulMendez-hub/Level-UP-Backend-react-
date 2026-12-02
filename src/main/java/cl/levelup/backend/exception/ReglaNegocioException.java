package cl.levelup.backend.exception;

/** Se incumple una regla de negocio o los datos enviados no son válidos (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
