package com.duoc.veterinaria.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cita_id", nullable = false)
    private Cita cita;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "factura_servicios", joinColumns = @JoinColumn(name = "factura_id"))
    @Column(name = "servicio")
    private List<String> servicios = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "factura_medicamentos", joinColumns = @JoinColumn(name = "factura_id"))
    @Column(name = "medicamento")
    private List<String> medicamentos = new ArrayList<>();

    @Column(nullable = false)
    private Double total = 0.0;

    public Factura() {
    }

    public Factura(Cita cita) {
        this.cita = cita;
    }

    @PrePersist
    public void prePersist() {
        if (this.fechaEmision == null) {
            this.fechaEmision = LocalDateTime.now();
        }
        if (this.total == null) {
            this.total = 0.0;
        }
    }

    public Long getId() {
        return id;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public List<String> getServicios() {
        return servicios;
    }

    public void setServicios(List<String> servicios) {
        this.servicios = servicios;
    }

    public List<String> getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(List<String> medicamentos) {
        this.medicamentos = medicamentos;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    @Transient
    public String getPacienteNombre() {
        return cita != null && cita.getPaciente() != null ? cita.getPaciente().getNombre() : "";
    }

    @Transient
    public String getDueno() {
        return cita != null && cita.getPaciente() != null ? cita.getPaciente().getDueno() : "";
    }
}