package com.duoc.veterinaria.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.repository.MascotaRepository;

@Controller
@RequestMapping
public class MascotaController {

    private static final String ESTADO_DISPONIBLE = "DISPONIBLE";

    private final MascotaRepository mascotaRepository;

    public MascotaController(MascotaRepository mascotaRepository) {
        this.mascotaRepository = mascotaRepository;
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) String especie,
                           @RequestParam(required = false) String ubicacion,
                           @RequestParam(required = false) String genero,
                           @RequestParam(required = false) Integer edad,
                           Model model) {
        especie = normalizeTextFilter(especie);
        ubicacion = normalizeTextFilter(ubicacion);
        genero = normalizeGeneroFilter(genero);

        List<Mascota> mascotas = mascotaRepository.buscarCatalogo(
                especie, ubicacion, genero, edad, ESTADO_DISPONIBLE
        );

        model.addAttribute("mascotas", mascotas);
        model.addAttribute("especie", especie);
        model.addAttribute("ubicacion", ubicacion);
        model.addAttribute("genero", genero);
        model.addAttribute("edad", edad);
        return "catalogo";
    }

    @GetMapping("/mascotas")
    public String listarMascotas(Model model) {
        model.addAttribute("mascotas", mascotaRepository.findAllByOrderByNombreAsc());
        return "mascotas/lista";
    }

    @GetMapping("/mascotas/nueva")
    public String nuevaMascota(Model model) {
        model.addAttribute("mascota", new Mascota());
        model.addAttribute("titulo", "Registrar Mascota");
        return "mascotas/formulario";
    }

    @GetMapping("/mascotas/editar/{id}")
    public String editarMascota(@PathVariable Long id, Model model) {
        Mascota mascota = mascotaRepository.findById(id).orElse(null);
        if (mascota == null) {
            return "redirect:/mascotas";
        }

        model.addAttribute("mascota", mascota);
        model.addAttribute("titulo", "Editar Mascota");
        return "mascotas/formulario";
    }

    @PostMapping("/mascotas/guardar")
    public String guardarMascota(@ModelAttribute Mascota mascota) {
        mascotaRepository.save(mascota);
        return "redirect:/mascotas";
    }

    @PostMapping("/mascotas/eliminar/{id}")
    public String eliminarMascota(@PathVariable Long id) {
        if (mascotaRepository.existsById(id)) {
            mascotaRepository.deleteById(id);
        }
        return "redirect:/mascotas";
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
