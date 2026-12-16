package com.example.ms_mediciones.controller;

import com.example.ms_mediciones.model.Medicion;
import com.example.ms_mediciones.service.MedicionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mediciones")
@RequiredArgsConstructor
public class MedicionController {

    private final MedicionService medicionService;

    @GetMapping
    public ResponseEntity<List<Medicion>> listarTodas() {
        return ResponseEntity.ok(
                medicionService.listarTodas()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicion> obtenerPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                medicionService.obtenerPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<Medicion> crear(
            @Valid @RequestBody Medicion medicion) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicionService.crear(medicion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicion> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Medicion medicion) {

        return ResponseEntity.ok(
                medicionService.actualizar(id, medicion)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        medicionService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}