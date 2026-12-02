package cl.levelup.backend.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Ciclo de vida de un pedido:
 * RECIBIDO → PREPARANDO → ENVIADO → ENTREGADO, y CANCELADO mientras no haya sido enviado.
 */
public enum EstadoPedido {
    RECIBIDO,
    PREPARANDO,
    ENVIADO,
    ENTREGADO,
    CANCELADO;

    /** Indica si la transición {@code this → destino} está permitida. */
    public boolean puedePasarA(EstadoPedido destino) {
        return switch (this) {
            case RECIBIDO -> destino == PREPARANDO || destino == CANCELADO;
            case PREPARANDO -> destino == ENVIADO || destino == CANCELADO;
            case ENVIADO -> destino == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }

    @JsonValue
    public String getValor() {
        return name().toLowerCase(Locale.ROOT);
    }

    @JsonCreator
    public static EstadoPedido desdeTexto(String texto) {
        if (texto != null) {
            for (EstadoPedido estado : values()) {
                if (estado.name().equalsIgnoreCase(texto.trim())) {
                    return estado;
                }
            }
        }
        throw new IllegalArgumentException("El estado \"" + texto + "\" no existe.");
    }
}
