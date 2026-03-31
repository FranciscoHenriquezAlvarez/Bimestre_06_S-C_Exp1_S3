package com.duoc.veterinaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.repository.MascotaRepository;

@RestController
@RequestMapping("/api/mascotas")
public class MascotaRestController {

    private static final String ESTADO_DISPONIBLE = "DISPONIBLE";

    private final MascotaRepository mascotaRepository;

    public MascotaRestController(MascotaRepository mascotaRepository) {
        this.mascotaRepository = mascotaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Mascota>> catalogo(@RequestParam(required = false) String especie,
                                                  @RequestParam(required = false) String ubicacion,
                                                  @RequestParam(required = false) String genero,
                                                  @RequestParam(required = false) Integer edad) {
        especie = normalizeTextFilter(especie);
        ubicacion = normalizeTextFilter(ubicacion);
        genero = normalizeGeneroFilter(genero);

        return ResponseEntity.ok(
                mascotaRepository.buscarCatalogo(especie, ubicacion, genero, edad, ESTADO_DISPONIBLE)
        );
    }

    @PostMapping
    public ResponseEntity<Mascota> crear(@RequestBody Mascota mascota) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mascotaRepository.save(mascota));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Mascota> actualizar(@PathVariable Long id, @RequestBody Mascota mascotaActualizada) {
        return mascotaRepository.findById(id)
                .map(mascota -> {
                    mascota.setNombre(mascotaActualizada.getNombre());
                    mascota.setEspecie(mascotaActualizada.getEspecie());
                    mascota.setRaza(mascotaActualizada.getRaza());
                    mascota.setEdad(mascotaActualizada.getEdad());
                    mascota.setGenero(mascotaActualizada.getGenero());
                    mascota.setUbicacion(mascotaActualizada.getUbicacion());
                    mascota.setEstadoAdopcion(mascotaActualizada.getEstadoAdopcion());
                    mascota.setFotoUrl(mascotaActualizada.getFotoUrl());

                    return ResponseEntity.ok(mascotaRepository.save(mascota));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!mascotaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        mascotaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private String normalizeTextFilter(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String normalizeGeneroFilter(String value) {
        String normalized = normalizeTextFilter(value);
        if (normalized == null || "Todos".equalsIgnoreCase(normalized)) {
            return null;
        }

        return normalized;
    }
}
