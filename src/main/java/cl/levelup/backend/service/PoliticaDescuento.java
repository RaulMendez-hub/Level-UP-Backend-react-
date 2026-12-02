package cl.levelup.backend.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Regla de descuentos de la tienda: quienes tienen correo Duoc reciben 20% de descuento de por vida
 * (es lo que promete el formulario de registro).
 */
@Component
public class PoliticaDescuento {

    public static final int PORCENTAJE_DUOC = 20;

    private static final List<String> DOMINIOS_DUOC = List.of("@duoc.cl", "@profesor.duoc.cl");

    /** Porcentaje de descuento (0-100) que corresponde al dueño de ese correo. */
    public int porcentajePara(String email) {
        if (email == null) {
            return 0;
        }
        String correo = email.trim().toLowerCase(Locale.ROOT);
        return DOMINIOS_DUOC.stream().anyMatch(correo::endsWith) ? PORCENTAJE_DUOC : 0;
    }

    /** Monto del descuento en pesos, redondeado hacia abajo (la tienda no regala fracciones de peso). */
    public long calcularDescuento(long subtotal, String email) {
        return subtotal * porcentajePara(email) / 100;
    }
}
