package cl.levelup.backend.dto;

import java.time.Instant;

/** Respuesta de /api/v1/status: sirve para comprobar que la API y la base de datos están conectadas. */
public record EstadoSistemaResponse(
        String aplicacion,
        String estado,
        Instant fecha,
        String baseDeDatos,
        String versionBaseDeDatos,
        boolean conexionBaseDeDatos) {
}
