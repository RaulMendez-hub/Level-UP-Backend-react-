package cl.levelup.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación Swagger: http://localhost:8080/swagger-ui.html
 * Para probar rutas protegidas: hacer POST /api/v1/auth/login, copiar el token y pulsar "Authorize".
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Level-Up Gamer API",
        version = "v1",
        description = """
                API REST de la tienda Level-Up Gamer.

                **Roles:** administrador (acceso total), vendedor (solo lectura de productos y pedidos) y \
                cliente (solo la tienda: compras, su perfil y sus pedidos).

                **Autenticación:** JWT. Inicia sesión en `POST /api/v1/auth/login`, copia el `token` \
                y pulsa **Authorize** (esquema `bearerAuth`)."""))
@SecurityScheme(
        name = OpenApiConfig.ESQUEMA_JWT,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Pega solo el token, sin la palabra Bearer.")
public class OpenApiConfig {

    public static final String ESQUEMA_JWT = "bearerAuth";
}
