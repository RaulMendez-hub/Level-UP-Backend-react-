package cl.levelup.backend.controller;

import cl.levelup.backend.config.OpenApiConfig;
import cl.levelup.backend.dto.ProductoRequest;
import cl.levelup.backend.dto.ProductoResponse;
import cl.levelup.backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiRutas.PRODUCTOS)
@Tag(name = "Productos", description = "Catálogo. Lectura pública; crear, editar y eliminar solo el administrador")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Se puede filtrar por categoría y/o buscar por nombre.")
    public List<ProductoResponse> listar(
            @Parameter(description = "Clave de categoría: consolas, accesorios, computadores, sillas, juegosMesa, merch")
            @RequestParam(required = false) String categoria,
            @Parameter(description = "Texto a buscar en el nombre (sin distinguir mayúsculas ni tildes)")
            @RequestParam(name = "q", required = false) String texto) {
        return productoService.listar(categoria, texto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un producto")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Crear un producto (administrador)")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest datos) {
        return productoService.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Editar un producto (administrador)")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest datos) {
        return productoService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Eliminar un producto (administrador)",
            description = "Los pedidos anteriores conservan el nombre y el precio con que se compró.")
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}
