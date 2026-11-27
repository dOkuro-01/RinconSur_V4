package cl.duoc.rinconsur.api;

import cl.duoc.rinconsur.model.Evento;
import cl.duoc.rinconsur.service.EventoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EventoController {
    private final EventoService servicio;
    public EventoController(EventoService servicio) { this.servicio = servicio; }
    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("estado", "OK", "servicio", "Rincón Sur API"); }
    @PostMapping("/eventos")
    public ResponseEntity<Evento> guardar(@Valid @RequestBody EventoRequest evento) {
        Evento creado = servicio.registrar(evento);
        return ResponseEntity.created(URI.create("/api/eventos/" + creado.getId())).body(creado);
    }
    @GetMapping("/eventos")
    public List<Evento> listar() { return servicio.listar(); }
    @GetMapping("/eventos/{id}")
    public ResponseEntity<Evento> buscar(@PathVariable Long id) {
        return servicio.buscar(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PutMapping("/eventos/{id}")
    public ResponseEntity<Evento> actualizar(@PathVariable Long id, @Valid @RequestBody EventoRequest evento) {
        return servicio.actualizar(id, evento).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/eventos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return servicio.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
