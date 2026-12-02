package cl.levelup.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PoliticaDescuentoTest {

    private final PoliticaDescuento politica = new PoliticaDescuento();

    @ParameterizedTest
    @CsvSource({
            "ana@duoc.cl, 20",
            "ANA@DUOC.CL, 20",
            "  profe@profesor.duoc.cl , 20",
            "pepe@gmail.com, 0",
            "otro@levelup.cl, 0",
            "x@duoc.cl.malicioso.com, 0",
            "x@fakeduoc.cl, 0"
    })
    void soloLosCorreosDuocTienenDescuento(String email, int esperado) {
        assertEquals(esperado, politica.porcentajePara(email));
    }

    @Test
    void sinCorreoNoHayDescuento() {
        assertEquals(0, politica.porcentajePara(null));
    }

    @Test
    void elDescuentoSeRedondeaHaciaAbajo() {
        assertEquals(20_000, politica.calcularDescuento(100_000, "ana@duoc.cl"));
        assertEquals(19_999, politica.calcularDescuento(99_999, "ana@duoc.cl"));
        assertEquals(0, politica.calcularDescuento(99_999, "pepe@gmail.com"));
    }
}
