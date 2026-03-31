package com.duoc.veterinaria.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "registros_medicos")
public class RegistroMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @Column(name = "fecha_consulta", nullable = false)
    private LocalDateTime fechaConsulta;

    @Column(nullable = false, length = 500)
    private String diagnostico;

    @Column(nullable = false, length = 1000)
    private String tratamiento;

    @Column(nullable = false, length = 1000)
    private String medicamentos;

    @Column(length = 1000)
    private String notas;

    public RegistroMedico() {
    }

    public RegistroMedico(Paciente paciente, String diagnostico, String tratamiento, String medicamentos, String notas) {
        this.paciente = paciente;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.medicamentos = medicamentos;
        this.notas = notas;
    }

    @PrePersist
    public void prePersist() {
        if (this.fechaConsulta == null) {
            this.fechaConsulta = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public LocalDateTime getFechaConsulta() {
        return fechaConsulta;
    }

    public void setFechaConsulta(LocalDateTime fechaConsulta) {
        this.fechaConsulta = fechaConsulta;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(String medicamentos) {
        this.medicamentos = medicamentos;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    @Transient
    public Long getPacienteId() {
        return paciente != null ? paciente.getId() : null;
    }

    @Transient
    public String getNombrePaciente() {
        return paciente != null ? paciente.getNombre() : "";
    }
}