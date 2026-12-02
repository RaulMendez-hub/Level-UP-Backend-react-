package cl.levelup.backend.service;

import cl.levelup.backend.domain.Categoria;
import cl.levelup.backend.domain.Producto;
import cl.levelup.backend.dto.ProductoRequest;
import cl.levelup.backend.dto.ProductoResponse;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.CategoriaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    /** Lista el catálogo; opcionalmente filtra por categoría y/o por texto en el nombre. */
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria, String texto) {
        String clave = limpiar(categoria);
        String busqueda = limpiar(texto);

        List<Producto> resultado;
        if (clave != null && busqueda != null) {
            resultado = productos.findByCategoriaClaveAndNombreContainingIgnoreCaseOrderByIdAsc(clave, busqueda);
        } else if (clave != null) {
            resultado = productos.findByCategoriaClaveOrderByIdAsc(clave);
        } else if (busqueda != null) {
            resultado = productos.findByNombreContainingIgnoreCaseOrderByIdAsc(busqueda);
        } else {
            resultado = productos.findAllByOrderByIdAsc();
        }
        return resultado.stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        Producto producto = new Producto();
        aplicar(producto, datos);
        return ProductoResponse.desde(productos.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto producto = buscar(id);
        aplicar(producto, datos);
        return ProductoResponse.desde(productos.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        // Los pedidos ya realizados conservan nombre y precio, por eso se puede eliminar sin romper el historial.
        productos.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con id " + id + "."));
    }

    private void aplicar(Producto producto, ProductoRequest datos) {
        Categoria categoria = categorias.findByClave(datos.categoria().trim())
                .orElseThrow(() -> new ReglaNegocioException("La categoría \"" + datos.categoria() + "\" no existe."));
        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(datos.descripcion().trim());
        producto.setPrecio(datos.precio());
        producto.setImagen(limpiar(datos.imagen()));
        producto.setCategoria(categoria);
    }

    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
