package cl.levelup.backend.service;

import cl.levelup.backend.domain.Categoria;
import cl.levelup.backend.domain.Producto;
import cl.levelup.backend.dto.ProductoRequest;
import cl.levelup.backend.dto.ProductoResponse;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.CategoriaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productos;
    @Mock
    private CategoriaRepository categorias;

    private ProductoService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ProductoService(productos, categorias);
    }

    @Test
    void creaUnProductoEnUnaCategoriaExistente() {
        when(categorias.findByClave("consolas")).thenReturn(Optional.of(new Categoria("consolas", "Consolas")));
        when(productos.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse respuesta = servicio.crear(
                new ProductoRequest("  Playstation 5 ", " Consola ", 799_990L, "consolas", "  "));

        assertEquals("Playstation 5", respuesta.nombre());
        assertEquals("Consola", respuesta.descripcion());
        assertEquals("consolas", respuesta.categoria());
        assertEquals(799_990, respuesta.precio());
        assertNull(respuesta.imagen());
    }

    @Test
    void noCreaProductosEnCategoriasInexistentes() {
        when(categorias.findByClave("juguetes")).thenReturn(Optional.empty());

        assertThrows(ReglaNegocioException.class,
                () -> servicio.crear(new ProductoRequest("X", "Y", 100L, "juguetes", null)));
        verify(productos, never()).save(any());
    }

    @Test
    void eliminarUnProductoInexistenteDa404() {
        when(productos.findById(77L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(77L));
        verify(productos, never()).delete(any());
    }

    @Test
    void listaFiltrandoPorCategoriaYTexto() {
        when(productos.findByCategoriaClaveAndNombreContainingIgnoreCaseOrderByIdAsc("sillas", "gamer"))
                .thenReturn(List.of());

        servicio.listar(" sillas ", " gamer ");

        verify(productos).findByCategoriaClaveAndNombreContainingIgnoreCaseOrderByIdAsc("sillas", "gamer");
    }

    @Test
    void sinFiltrosListaTodoElCatalogo() {
        when(productos.findAllByOrderByIdAsc()).thenReturn(List.of());

        servicio.listar(null, "   ");

        verify(productos).findAllByOrderByIdAsc();
    }
}
