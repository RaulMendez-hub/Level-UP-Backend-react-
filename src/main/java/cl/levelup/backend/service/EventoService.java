package cl.levelup.backend.service;

import cl.levelup.backend.domain.Evento;
import cl.levelup.backend.dto.EventoRequest;
import cl.levelup.backend.dto.EventoResponse;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.ReglaNegocioException;
import cl.levelup.backend.repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventoService {

    private final EventoRepository eventos;

    public EventoService(EventoRepository eventos) {
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<EventoResponse> listar() {
        return eventos.findAllByOrderByFechaInicioAsc().stream().map(EventoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public EventoResponse obtener(Long id) {
        return EventoResponse.desde(buscar(id));
    }

    @Transactional
    public EventoResponse crear(EventoRequest datos) {
        Evento evento = new Evento();
        aplicar(evento, datos);
        return EventoResponse.desde(eventos.save(evento));
    }

    @Transactional
    public EventoResponse actualizar(Long id, EventoRequest datos) {
        Evento evento = buscar(id);
        aplicar(evento, datos);
        return EventoResponse.desde(eventos.save(evento));
    }

    @Transactional
    public void eliminar(Long id) {
        eventos.delete(buscar(id));
    }

    private Evento buscar(Long id) {
        return eventos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un evento con id " + id + "."));
    }

    private void aplicar(Evento evento, EventoRequest datos) {
        if (datos.fechaFin().isBefore(datos.fechaInicio())) {
            throw new ReglaNegocioException("La fecha de término no puede ser anterior a la de inicio.");
        }
        evento.setNombre(datos.nombre().trim());
        evento.setDescripcion(datos.descripcion().trim());
        evento.setFechaInicio(datos.fechaInicio());
        evento.setFechaFin(datos.fechaFin());
        evento.setFechaTexto(limpiar(datos.fechaTexto()));
        evento.setLugar(datos.lugar().trim());
        evento.setUrlUbicacion(limpiar(datos.urlUbicacion()));
        evento.setImagen(limpiar(datos.imagen()));
    }

    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
