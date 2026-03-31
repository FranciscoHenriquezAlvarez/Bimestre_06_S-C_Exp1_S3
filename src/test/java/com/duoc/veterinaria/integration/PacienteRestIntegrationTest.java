package com.duoc.veterinaria.integration;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.duoc.veterinaria.support.IntegrationTestSupport;
import tools.jackson.core.type.TypeReference;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PacienteRestIntegrationTest extends IntegrationTestSupport {

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        citaRepository.deleteAll();
        pacienteRepository.deleteAll();
        adminToken = bearerToken("admin", "admin123");
    }

    @Test
    void accesoSinTokenAListarPacientesEsRechazado() throws Exception {
        mockMvc.perform(get("/api/pacientes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accesoConTokenAListarPacientesFunciona() throws Exception {
        pacienteRepository.save(new com.duoc.veterinaria.model.Paciente("Luna", "Perro", "Mestiza", 3, "Carlos"));

        mockMvc.perform(get("/api/pacientes")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Luna"));
    }

    @Test
    void crudCompletoDePacientesFunciona() throws Exception {
        String createResponse = mockMvc.perform(post("/api/pacientes")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Luna",
                                  "especie": "Perro",
                                  "raza": "Mestiza",
                                  "edad": 3,
                                  "dueno": "Carlos Soto"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Luna"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = extractId(createResponse);

        mockMvc.perform(get("/api/pacientes/{id}", id)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueno").value("Carlos Soto"));

        mockMvc.perform(put("/api/pacientes/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Luna",
                                  "especie": "Perro",
                                  "raza": "Labrador",
                                  "edad": 4,
                                  "dueno": "Carlos Soto"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.raza").value("Labrador"))
                .andExpect(jsonPath("$.edad").value(4));

        mockMvc.perform(delete("/api/pacientes/{id}", id)
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/pacientes/{id}", id)
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerPacienteInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/pacientes/999999")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    private Long extractId(String response) throws Exception {
        Map<String, Object> payload = objectMapper.readValue(response, new TypeReference<>() {});
        return Long.valueOf(payload.get("id").toString());
    }
}
