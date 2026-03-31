package com.duoc.veterinaria.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.duoc.veterinaria.model.RegistroMedico;

public interface RegistroMedicoRepository extends JpaRepository<RegistroMedico, Long> {

    List<RegistroMedico> findAllByOrderByFechaConsultaDesc();

    List<RegistroMedico> findByPaciente_IdOrderByFechaConsultaDesc(Long pacienteId);
}