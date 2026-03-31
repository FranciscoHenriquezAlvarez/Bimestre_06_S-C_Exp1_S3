package com.duoc.veterinaria.controller;

import com.duoc.veterinaria.model.Cita;
import com.duoc.veterinaria.model.Factura;
import com.duoc.veterinaria.repository.CitaRepository;
import com.duoc.veterinaria.repository.FacturaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

    private final FacturaRepository facturaRepository;
    private final CitaRepository citaRepository;

    public FacturaController(FacturaRepository facturaRepository, CitaRepository citaRepository) {
        this.facturaRepository = facturaRepository;
        this.citaRepository = citaRepository;
    }

    @GetMapping
    public String listarFacturas(Model model) {
        model.addAttribute("facturas", facturaRepository.findAllByOrderByFechaEmisionDesc());
        return "facturas/lista";
    }

    @GetMapping("/nueva/{citaId}")
    public String mostrarFormularioNueva(@PathVariable Long citaId, Model model) {
        Cita cita = citaRepository.findById(citaId).orElse(null);
        if (cita == null) {
            return "redirect:/citas";
        }

        Factura factura = new Factura();
        model.addAttribute("factura", factura);
        model.addAttribute("cita", cita);
        return "facturas/nueva";
    }

    @PostMapping("/guardar")
    public String guardarFactura(@RequestParam Long citaId,
                                 @RequestParam(required = false) List<String> serviciosList,
                                 @RequestParam(required = false) List<String> medicamentosList) {

        Cita cita = citaRepository.findById(citaId).orElse(null);
        if (cita == null) {
            return "redirect:/citas";
        }

        Factura factura = new Factura();
        factura.setCita(cita);
        factura.setServicios(serviciosList != null ? new ArrayList<>(serviciosList) : new ArrayList<>());
        factura.setMedicamentos(medicamentosList != null ? new ArrayList<>(medicamentosList) : new ArrayList<>());

        double total = factura.getServicios().size() * 25000 + factura.getMedicamentos().size() * 5000;
        factura.setTotal(total);

        facturaRepository.save(factura);
        return "redirect:/facturas";
    }

    @GetMapping("/ver/{id}")
    public String verFactura(@PathVariable Long id, Model model) {
        Factura factura = facturaRepository.findById(id).orElse(null);
        if (factura == null) {
            return "redirect:/facturas";
        }

        model.addAttribute("factura", factura);
        return "facturas/ver";
    }
}