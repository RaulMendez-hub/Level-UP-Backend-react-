package cl.levelup.backend.dto;

/** Expresiones regulares compartidas por los DTOs (las mismas reglas que valida el frontend). */
public final class Validaciones {

    public static final String EMAIL = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    public static final String TELEFONO = "^\\+?[0-9\\s().\\-]{8,20}$";
    /** RUN sin puntos ni guion: entre 7 y 9 caracteres (el último puede ser K). */
    public static final String RUN = "^[0-9]{6,8}[0-9kK]$";

    public static final String MSG_EMAIL = "El correo electrónico no es válido.";

    private Validaciones() {
    }
}
