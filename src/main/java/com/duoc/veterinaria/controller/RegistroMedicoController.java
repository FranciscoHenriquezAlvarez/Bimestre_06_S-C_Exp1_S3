package com.duoc.veterinaria.controller;

import com.duoc.veterinaria.model.Paciente;
import com.duoc.veterinaria.model.RegistroMedico;
import com.duoc.veterinaria.repository.PacienteRepository;
import com.duoc.veterinaria.repository.RegistroMedicoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/registros-medicos")
public class RegistroMedicoController {

    private final RegistroMedicoRepository registroMedicoRepository;
    private final PacienteRepository pacienteRepository;

    public RegistroMedicoController(RegistroMedicoRepository registroMedicoRepository,
                                    PacienteRepository pacienteRepository) {
        this.registroMedicoRepository = registroMedicoRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @GetMapping
    public String listarRegistros(Model model) {
        model.addAttribute("registros", registroMedicoRepository.findAllByOrderByFechaConsultaDesc());
        return "registros/lista";
    }

    @GetMapping("/paciente/{pacienteId}")
    public String verRegistrosPaciente(@PathVariable Long pacienteId, Model model) {
        Paciente paciente = pacienteRepository.findById(pacienteId).orElse(null);
        if (paciente == null) {
            return "redirect:/pacientes";
        }

        model.addAttribute("registros", registroMedicoRepository.findByPaciente_IdOrderByFechaConsultaDesc(pacienteId));
        model.addAttribute("paciente", paciente);
        return "registros/paciente";
    }

    @GetMapping("/nuevo/{pacienteId}")
    public String mostrarFormularioNuevo(@PathVariable Long pacienteId, Model model) {
        Paciente paciente = pacienteRepository.findById(pacienteId).orElse(null);
        if (paciente == null) {
            return "redirect:/pacientes";
        }

        model.addAttribute("registro", new RegistroMedico());
        model.addAttribute("paciente", paciente);
        return "registros/nuevo";
    }

    @PostMapping("/guardar")
    public String guardarRegistro(@RequestParam Long pacienteId,
                                  @RequestParam String diagnostico,
                                  @RequestParam String tratamiento,
                                  @RequestParam String medicamentos,
                                  @RequestParam(required = false) String notas) {

        Paciente paciente = pacienteRepository.findById(pacienteId).orElse(null);
        if (paciente == null) {
            return "redirect:/pacientes";
        }

        RegistroMedico registro = new RegistroMedico();
        registro.setPaciente(paciente);
        registro.setDiagnostico(diagnostico);
        registro.setTratamiento(tratamiento);
        registro.setMedicamentos(medicamentos);
        registro.setNotas(notas);

        registroMedicoRepository.save(registro);
        return "redirect:/registros-medicos/paciente/" + pacienteId;
    }
}