package com.duoc.veterinaria.controller;

import com.duoc.veterinaria.model.Cita;
import com.duoc.veterinaria.model.Paciente;
import com.duoc.veterinaria.repository.CitaRepository;
import com.duoc.veterinaria.repository.PacienteRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/citas")
public class CitaController {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;

    public CitaController(CitaRepository citaRepository, PacienteRepository pacienteRepository) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @GetMapping
    public String listarCitas(Model model) {
        model.addAttribute("citas", citaRepository.findAll());
        return "citas/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNueva(Model model) {
        model.addAttribute("cita", new Cita());
        model.addAttribute("pacientes", pacienteRepository.findAll());
        return "citas/nueva";
    }

    @PostMapping("/guardar")
    public String guardarCita(@RequestParam Long pacienteId,
                              @RequestParam String fecha,
                              @RequestParam String hora,
                              @RequestParam String motivo,
                              @RequestParam String veterinario) {
        try {
            Paciente paciente = pacienteRepository.findById(pacienteId).orElse(null);
            if (paciente == null) {
                return "redirect:/citas/nueva?error=paciente";
            }

            Cita cita = new Cita(
                    paciente,
                    LocalDate.parse(fecha),
                    LocalTime.parse(hora),
                    motivo,
                    veterinario
            );

            citaRepository.save(cita);
            return "redirect:/citas";

        } catch (DateTimeParseException e) {
            return "redirect:/citas/nueva?error=formato";
        }
    }
}