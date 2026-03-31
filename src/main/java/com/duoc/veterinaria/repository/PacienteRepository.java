package com.duoc.veterinaria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duoc.veterinaria.model.Paciente;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
}