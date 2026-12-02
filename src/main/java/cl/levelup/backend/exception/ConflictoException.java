package cl.levelup.backend.exception;

/** La operación choca con el estado actual de los datos, por ejemplo un correo ya registrado (HTTP 409). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
