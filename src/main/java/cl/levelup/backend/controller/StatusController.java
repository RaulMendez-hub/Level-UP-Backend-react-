package cl.levelup.backend.controller;

import cl.levelup.backend.dto.EstadoSistemaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.time.Instant;

@RestController
@RequestMapping(ApiRutas.STATUS)
@Tag(name = "Estado", description = "Comprobación de que la API y la base de datos están conectadas")
public class StatusController {

    private final DataSource dataSource;
    private final String aplicacion;

    public StatusController(DataSource dataSource, @Value("${spring.application.name}") String aplicacion) {
        this.dataSource = dataSource;
        this.aplicacion = aplicacion;
    }

    @GetMapping
    @Operation(summary = "Estado de la API y de la conexión a la base de datos")
    public ResponseEntity<EstadoSistemaResponse> estado() {
        try (Connection conexion = dataSource.getConnection()) {
            DatabaseMetaData meta = conexion.getMetaData();
            boolean valida = conexion.isValid(2);
            EstadoSistemaResponse cuerpo = new EstadoSistemaResponse(aplicacion, valida ? "UP" : "DOWN",
                    Instant.now(), meta.getDatabaseProductName(), meta.getDatabaseProductVersion(), valida);
            return ResponseEntity.status(valida ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(cuerpo);
        } catch (SQLException ex) {
            EstadoSistemaResponse cuerpo = new EstadoSistemaResponse(aplicacion, "DOWN", Instant.now(),
                    null, null, false);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(cuerpo);
        }
    }
}
