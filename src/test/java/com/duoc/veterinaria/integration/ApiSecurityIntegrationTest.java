package com.duoc.veterinaria.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.support.IntegrationTestSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiSecurityIntegrationTest extends IntegrationTestSupport {

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        citaRepository.deleteAll();
        pacienteRepository.deleteAll();
        mascotaRepository.deleteAll();
        mascotaRepository.save(new Mascota("Luna", "Perro", "Mestiza", 3, "Hembra", "Santiago Centro", "DISPONIBLE", "https://img/luna"));
        adminToken = bearerToken("admin", "admin123");
    }

    @Test
    void endpointsPublicosDelCatalogoSonAccesiblesSinToken() throws Exception {
        mockMvc.perform(get("/api/mascotas"))
                .andExpect(status().isOk());
    }

    @Test
    void endpointsPrivadosDePacientesCitasYMascotasRequierenAutenticacion() throws Exception {
        mockMvc.perform(get("/api/pacientes"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/mascotas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Kira",
                                  "especie": "Perro",
                                  "raza": "Mestiza",
                                  "edad": 2,
                                  "genero": "Hembra",
                                  "ubicacion": "Nunoa",
                                  "estadoAdopcion": "DISPONIBLE",
                                  "fotoUrl": "https://img/kira"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenValidoPermiteAccederAEndpointsProtegidosEsperados() throws Exception {
        mockMvc.perform(get("/api/pacientes")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/mascotas")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Kira",
                                  "especie": "Perro",
                                  "raza": "Mestiza",
                                  "edad": 2,
                                  "genero": "Hembra",
                                  "ubicacion": "Nunoa",
                                  "estadoAdopcion": "DISPONIBLE",
                                  "fotoUrl": "https://img/kira"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void tokenInvalidoNoPermiteAccesoIndebido() throws Exception {
        mockMvc.perform(get("/api/pacientes")
                        .header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }
}
