package com.duoc.veterinaria.integration;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.duoc.veterinaria.model.Paciente;
import com.duoc.veterinaria.support.IntegrationTestSupport;
import tools.jackson.core.type.TypeReference;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CitaRestIntegrationTest extends IntegrationTestSupport {

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        citaRepository.deleteAll();
        pacienteRepository.deleteAll();
        adminToken = bearerToken("admin", "admin123");
    }

    @Test
    void accesoSinTokenAListarCitasEsRechazado() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accesoConTokenAListarCitasFunciona() throws Exception {
        Paciente paciente = pacienteRepository.save(new Paciente("Milo", "Gato", "Siames", 2, "Ana"));
        citaRepository.save(new com.duoc.veterinaria.model.Cita(
                paciente,
                java.time.LocalDate.of(2026, 3, 29),
                java.time.LocalTime.of(10, 30),
                "Control general",
                "Dr. Juan Pérez"
        ));

        mockMvc.perform(get("/api/citas")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].motivo").value("Control general"));
    }

    @Test
    void crudCompletoDeCitasFuncionaConPacienteValido() throws Exception {
        Paciente paciente = pacienteRepository.save(new Paciente("Milo", "Gato", "Siames", 2, "Ana"));

        String createResponse = mockMvc.perform(post("/api/citas")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": %d,
                                  "fecha": "2026-03-29",
                                  "hora": "10:30",
                                  "motivo": "Control general",
                                  "veterinario": "Dr. Juan Pérez"
                                }
                                """.formatted(paciente.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.motivo").value("Control general"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long citaId = extractId(createResponse);

        mockMvc.perform(get("/api/citas/{id}", citaId)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paciente.id").value(paciente.getId()))
                .andExpect(jsonPath("$.veterinario").value("Dr. Juan Pérez"));

        mockMvc.perform(put("/api/citas/{id}", citaId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": %d,
                                  "fecha": "2026-03-30",
                                  "hora": "11:00",
                                  "motivo": "Vacunacion",
                                  "veterinario": "Dr. María López"
                                }
                                """.formatted(paciente.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motivo").value("Vacunacion"))
                .andExpect(jsonPath("$.veterinario").value("Dr. María López"));

        mockMvc.perform(delete("/api/citas/{id}", citaId)
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/citas/{id}", citaId)
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void obtenerCitaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/citas/999999")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearCitaConFechaHoraInvalidaDevuelve400() throws Exception {
        Paciente paciente = pacienteRepository.save(new Paciente("Milo", "Gato", "Siames", 2, "Ana"));

        mockMvc.perform(post("/api/citas")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pacienteId": %d,
                                  "fecha": "2026-99-99",
                                  "hora": "99:99",
                                  "motivo": "Control general",
                                  "veterinario": "Dr. Juan Pérez"
                                }
                                """.formatted(paciente.getId())))
                .andExpect(status().isBadRequest());
    }

    private Long extractId(String response) throws Exception {
        Map<String, Object> payload = objectMapper.readValue(response, new TypeReference<>() {});
        return Long.valueOf(payload.get("id").toString());
    }
}
