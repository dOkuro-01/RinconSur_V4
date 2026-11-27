package cl.duoc.rinconsur.service;

import cl.duoc.rinconsur.model.Evento;
import cl.duoc.rinconsur.repository.EventoRepository;
import cl.duoc.rinconsur.api.EventoRequest;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EventoService {
    private final EventoRepository repositorio;
    public EventoService(EventoRepository repositorio) { this.repositorio = repositorio; }
    public Evento registrar(EventoRequest e) { return repositorio.save(new Evento(e.tipo(), e.detalle())); }
    public List<Evento> listar() { return repositorio.findAll(); }
    public Optional<Evento> buscar(Long id) { return repositorio.findById(id); }
    public Optional<Evento> actualizar(Long id, EventoRequest datos) {
        return repositorio.findById(id).map(actual -> {
            actual.setTipo(datos.tipo());
            actual.setDetalle(datos.detalle());
            return repositorio.save(actual);
        });
    }
    public boolean eliminar(Long id) {
        if (!repositorio.existsById(id)) return false;
        repositorio.deleteById(id);
        return true;
    }
}
