package cl.levelup.backend.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstadoPedidoTest {

    @ParameterizedTest
    @CsvSource({
            "RECIBIDO, PREPARANDO",
            "RECIBIDO, CANCELADO",
            "PREPARANDO, ENVIADO",
            "PREPARANDO, CANCELADO",
            "ENVIADO, ENTREGADO"
    })
    void permiteLasTransicionesDelFlujoNormal(EstadoPedido origen, EstadoPedido destino) {
        assertTrue(origen.puedePasarA(destino));
    }

    @ParameterizedTest
    @CsvSource({
            "RECIBIDO, ENVIADO",
            "RECIBIDO, ENTREGADO",
            "PREPARANDO, RECIBIDO",
            "ENVIADO, CANCELADO",
            "ENVIADO, PREPARANDO",
            "ENTREGADO, CANCELADO",
            "ENTREGADO, RECIBIDO",
            "CANCELADO, RECIBIDO",
            "CANCELADO, PREPARANDO"
    })
    void rechazaLasTransicionesInvalidas(EstadoPedido origen, EstadoPedido destino) {
        assertFalse(origen.puedePasarA(destino));
    }

    @Test
    void sePuedeLeerDesdeTextoEnCualquierMayuscula() {
        assertEquals(EstadoPedido.PREPARANDO, EstadoPedido.desdeTexto("preparando"));
        assertEquals(EstadoPedido.ENTREGADO, EstadoPedido.desdeTexto(" ENTREGADO "));
        assertEquals("cancelado", EstadoPedido.CANCELADO.getValor());
    }

    @Test
    void unEstadoDesconocidoLanzaError() {
        assertThrows(IllegalArgumentException.class, () -> EstadoPedido.desdeTexto("perdido"));
        assertThrows(IllegalArgumentException.class, () -> EstadoPedido.desdeTexto(null));
    }

    @Test
    void losRolesSeSerializanEnMinusculasYTienenAutoridadConPrefijo() {
        assertEquals("vendedor", Rol.VENDEDOR.getValor());
        assertEquals("ROLE_ADMINISTRADOR", Rol.ADMINISTRADOR.getAuthority());
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("Cliente"));
        assertThrows(IllegalArgumentException.class, () -> Rol.desdeTexto("superusuario"));
    }
}
