package com.example.alerta_backend.controller;

import com.example.alerta_backend.model.Medicion;
import com.example.alerta_backend.repository.MedicionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mediciones")
@CrossOrigin(origins = "*")
public class MedicionController {

    private final MedicionRepository repository;

    public MedicionController(MedicionRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void cargarDatosIniciales() {
        if (repository.count() == 0) {
            repository.save(new Medicion(null, 1, "Galpón Norte", 24.5, 62.0, "NORMAL", "30/11/2026 20:00"));
        }
    }

    @GetMapping
    public List<Medicion> listarTodas() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicion> obtenerPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Medicion crear(@RequestBody Medicion medicion) {
        medicion.setId(null);
        return repository.save(medicion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicion> actualizar(@PathVariable Long id, @RequestBody Medicion datos) {
        return repository.findById(id).map(m -> {
            m.setGalponId(datos.getGalponId());
            m.setNombreGalpon(datos.getNombreGalpon());
            m.setTemperatura(datos.getTemperatura());
            m.setHumedad(datos.getHumedad());
            m.setEstado(datos.getEstado());
            m.setFechaHora(datos.getFechaHora());
            return ResponseEntity.ok(repository.save(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}