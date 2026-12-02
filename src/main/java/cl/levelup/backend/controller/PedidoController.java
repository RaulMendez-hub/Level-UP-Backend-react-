package cl.levelup.backend.controller;

import cl.levelup.backend.config.OpenApiConfig;
import cl.levelup.backend.domain.Rol;
import cl.levelup.backend.dto.CambioEstadoRequest;
import cl.levelup.backend.dto.PedidoRequest;
import cl.levelup.backend.dto.PedidoResponse;
import cl.levelup.backend.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiRutas.PEDIDOS)
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
@Tag(name = "Pedidos", description = "Compras. El cliente compra y ve los suyos; el vendedor ve todos (solo lectura); "
        + "el administrador además cambia el estado")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    @Operation(summary = "Crear un pedido (checkout)",
            description = "Se envían los productos con su cantidad y los datos de entrega. El servidor calcula "
                    + "precios, descuento (20% con correo Duoc) y total.")
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest solicitud, Authentication autenticacion) {
        return pedidoService.crear(autenticacion.getName(), solicitud);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    @Operation(summary = "Listar todos los pedidos (administrador y vendedor)")
    public List<PedidoResponse> listar() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/mis-pedidos")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar mis pedidos")
    public List<PedidoResponse> misPedidos(Authentication autenticacion) {
        return pedidoService.listarDeUsuario(autenticacion.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Detalle de un pedido",
            description = "Administrador y vendedor ven cualquiera; el cliente solo los suyos.")
    public PedidoResponse obtener(@PathVariable Long id, Authentication autenticacion) {
        boolean puedeVerTodos = autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(Rol.ADMINISTRADOR.getAuthority())
                        || a.getAuthority().equals(Rol.VENDEDOR.getAuthority()));
        return pedidoService.obtener(id, autenticacion.getName(), puedeVerTodos);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Cambiar el estado de un pedido (administrador)",
            description = "recibido → preparando → enviado → entregado; se puede cancelar antes del envío.")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest datos) {
        return pedidoService.cambiarEstado(id, datos.estado());
    }
}
