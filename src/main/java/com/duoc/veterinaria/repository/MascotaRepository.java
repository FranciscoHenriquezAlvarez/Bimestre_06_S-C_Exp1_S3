package com.duoc.veterinaria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.duoc.veterinaria.model.Mascota;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    @Query("""
            SELECT m
            FROM Mascota m
            WHERE m.estadoAdopcion = :estadoAdopcion
              AND (:especie IS NULL OR LOWER(m.especie) LIKE LOWER(CONCAT('%', :especie, '%')))
              AND (:ubicacion IS NULL OR LOWER(m.ubicacion) LIKE LOWER(CONCAT('%', :ubicacion, '%')))
              AND (:genero IS NULL OR LOWER(m.genero) = LOWER(:genero))
              AND (:edad IS NULL OR m.edad = :edad)
            ORDER BY m.nombre ASC
            """)
    List<Mascota> buscarCatalogo(@Param("especie") String especie,
                                 @Param("ubicacion") String ubicacion,
                                 @Param("genero") String genero,
                                 @Param("edad") Integer edad,
                                 @Param("estadoAdopcion") String estadoAdopcion);

    List<Mascota> findAllByOrderByNombreAsc();

    long countByEstadoAdopcion(String estadoAdopcion);
}
