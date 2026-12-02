package cl.levelup.backend.dto;

import cl.levelup.backend.domain.Evento;

import java.time.LocalDate;

public record EventoResponse(
        Long id,
        String nombre,
        String descripcion,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String fechaTexto,
        String lugar,
        String urlUbicacion,
        String imagen) {

    public static EventoResponse desde(Evento e) {
        return new EventoResponse(e.getId(), e.getNombre(), e.getDescripcion(), e.getFechaInicio(), e.getFechaFin(),
                e.getFechaTexto(), e.getLugar(), e.getUrlUbicacion(), e.getImagen());
    }
}
