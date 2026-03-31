package com.duoc.veterinaria.controller;

import com.duoc.veterinaria.repository.CitaRepository;
import com.duoc.veterinaria.repository.FacturaRepository;
import com.duoc.veterinaria.repository.MascotaRepository;
import com.duoc.veterinaria.repository.PacienteRepository;
import com.duoc.veterinaria.repository.RegistroMedicoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PacienteRepository pacienteRepository;
    private final CitaRepository citaRepository;
    private final RegistroMedicoRepository registroMedicoRepository;
    private final FacturaRepository facturaRepository;
    private final MascotaRepository mascotaRepository;

    public HomeController(PacienteRepository pacienteRepository,
                          CitaRepository citaRepository,
                          RegistroMedicoRepository registroMedicoRepository,
                          FacturaRepository facturaRepository,
                          MascotaRepository mascotaRepository) {
        this.pacienteRepository = pacienteRepository;
        this.citaRepository = citaRepository;
        this.registroMedicoRepository = registroMedicoRepository;
        this.facturaRepository = facturaRepository;
        this.mascotaRepository = mascotaRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/catalogo";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalPacientes", pacienteRepository.count());
        model.addAttribute("totalCitas", citaRepository.count());
        model.addAttribute("totalRegistros", registroMedicoRepository.count());
        model.addAttribute("totalFacturas", facturaRepository.count());
        model.addAttribute("totalMascotasDisponibles", mascotaRepository.countByEstadoAdopcion("DISPONIBLE"));
        return "dashboard";
    }
}
