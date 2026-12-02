package cl.levelup.backend.controller;

import cl.levelup.backend.config.OpenApiConfig;
import cl.levelup.backend.dto.NoticiaRequest;
import cl.levelup.backend.dto.NoticiaResponse;
import cl.levelup.backend.service.NoticiaService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiRutas.NOTICIAS)
@Tag(name = "Noticias", description = "Noticias de la portada. Lectura pública; escritura solo administrador")
public class NoticiaController {

    private final NoticiaService noticiaService;

    public NoticiaController(NoticiaService noticiaService) {
        this.noticiaService = noticiaService;
    }

    @GetMapping
    @Operation(summary = "Listar noticias")
    public List<NoticiaResponse> listar() {
        return noticiaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una noticia")
    public NoticiaResponse obtener(@PathVariable Long id) {
        return noticiaService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Crear una noticia (administrador)")
    public NoticiaResponse crear(@Valid @RequestBody NoticiaRequest datos) {
        return noticiaService.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Editar una noticia (administrador)")
    public NoticiaResponse actualizar(@PathVariable Long id, @Valid @RequestBody NoticiaRequest datos) {
        return noticiaService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Eliminar una noticia (administrador)")
    public void eliminar(@PathVariable Long id) {
        noticiaService.eliminar(id);
    }
}
