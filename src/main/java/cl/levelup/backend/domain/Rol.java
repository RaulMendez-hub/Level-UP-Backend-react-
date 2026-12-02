package cl.levelup.backend.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Roles del sistema.
 * <ul>
 *   <li>ADMINISTRADOR: acceso total.</li>
 *   <li>VENDEDOR: solo lectura de productos y pedidos.</li>
 *   <li>CLIENTE: solo la tienda (compras y su propio perfil/pedidos).</li>
 * </ul>
 * En el JSON viaja en minúsculas ("administrador", "vendedor", "cliente"), igual que en el frontend.
 */
public enum Rol {
    ADMINISTRADOR,
    VENDEDOR,
    CLIENTE;

    /** Nombre de la autoridad que usa Spring Security (hasRole('ADMINISTRADOR') la compara sin el prefijo). */
    public String getAuthority() {
        return "ROLE_" + name();
    }

    @JsonValue
    public String getValor() {
        return name().toLowerCase(Locale.ROOT);
    }

    @JsonCreator
    public static Rol desdeTexto(String texto) {
        if (texto != null) {
            for (Rol rol : values()) {
                if (rol.name().equalsIgnoreCase(texto.trim())) {
                    return rol;
                }
            }
        }
        throw new IllegalArgumentException("El rol \"" + texto + "\" no existe.");
    }
}
