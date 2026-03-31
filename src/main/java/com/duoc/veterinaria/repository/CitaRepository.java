package com.duoc.veterinaria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duoc.veterinaria.model.Cita;

public interface CitaRepository extends JpaRepository<Cita, Long> {
}