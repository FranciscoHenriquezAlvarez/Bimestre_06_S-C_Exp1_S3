package com.duoc.veterinaria.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.duoc.veterinaria.dto.CitaRequest;
import com.duoc.veterinaria.model.Cita;
import com.duoc.veterinaria.model.Paciente;
import com.duoc.veterinaria.repository.CitaRepository;
import com.duoc.veterinaria.repository.PacienteRepository;

@RestController
@RequestMapping("/api/citas")
public class CitaRestController {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;

    public CitaRestController(CitaRepository citaRepository, PacienteRepository pacienteRepository) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @GetMapping
    public ResponseEntity<List<Cita>> listar() {
        return ResponseEntity.ok(citaRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cita> obtenerPorId(@PathVariable Long id) {
        return citaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> guardar(@RequestBody CitaRequest request) {
        return guardarCita(request, new Cita(), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody CitaRequest request) {
        return citaRepository.findById(id)
                .<ResponseEntity<?>>map(cita -> guardarCita(request, cita, HttpStatus.OK))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!citaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        citaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<?> guardarCita(CitaRequest request, Cita cita, HttpStatus successStatus) {
        Paciente paciente = pacienteRepository.findById(request.getPacienteId()).orElse(null);

        if (paciente == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Paciente no encontrado");
        }

        try {
            cita.setPaciente(paciente);
            cita.setFecha(LocalDate.parse(request.getFecha()));
            cita.setHora(LocalTime.parse(request.getHora()));
            cita.setMotivo(request.getMotivo());
            cita.setVeterinario(request.getVeterinario());

            return ResponseEntity.status(successStatus).body(citaRepository.save(cita));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Formato de fecha u hora inválido");
        }
    }
}
