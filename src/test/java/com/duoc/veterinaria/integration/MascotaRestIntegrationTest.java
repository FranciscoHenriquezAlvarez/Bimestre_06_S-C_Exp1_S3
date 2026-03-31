package com.duoc.veterinaria.integration;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.support.IntegrationTestSupport;
import tools.jackson.core.type.TypeReference;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MascotaRestIntegrationTest extends IntegrationTestSupport {

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        mascotaRepository.deleteAll();
        mascotaRepository.save(new Mascota("Luna", "Perro", "Mestiza", 3, "Hembra", "Santiago Centro", "DISPONIBLE", "https://img/luna"));
        mascotaRepository.save(new Mascota("Milo", "Gato", "Siames", 2, "Macho", "Providencia", "DISPONIBLE", "https://img/milo"));
        mascotaRepository.save(new Mascota("Toby", "Perro", "Beagle", 2, "Macho", "Providencia", "DISPONIBLE", "https://img/toby"));
        mascotaRepository.save(new Mascota("Nina", "Perro", "Poodle", 4, "Hembra", "La Florida", "ADOPTADA", "https://img/nina"));
        adminToken = bearerToken("admin", "admin123");
    }

    @Test
    void catalogoPublicoRespondeSinTokenYDevuelveDisponibles() throws Exception {
        mockMvc.perform(get("/api/mascotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].estadoAdopcion", not(hasItem("ADOPTADA"))));
    }

    @Test
    void busquedaPublicaPorEspecieFuncionaConUnicoCriterio() throws Exception {
        mockMvc.perform(get("/api/mascotas").param("especie", "Perro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].nombre", hasItem("Luna")))
                .andExpect(jsonPath("$[*].nombre", hasItem("Toby")));
    }

    @Test
    void busquedaPublicaPorUbicacionFuncionaConUnicoCriterio() throws Exception {
        mockMvc.perform(get("/api/mascotas").param("ubicacion", "Providencia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].nombre", hasItem("Milo")))
                .andExpect(jsonPath("$[*].nombre", hasItem("Toby")));
    }

    @Test
    void busquedaPublicaPorGeneroFuncionaConUnicoCriterio() throws Exception {
        mockMvc.perform(get("/api/mascotas").param("genero", "Macho"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].nombre", hasItem("Milo")))
                .andExpect(jsonPath("$[*].nombre", hasItem("Toby")));
    }

    @Test
    void busquedaPublicaPorEdadFuncionaConUnicoCriterio() throws Exception {
        mockMvc.perform(get("/api/mascotas").param("edad", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].nombre", hasItem("Milo")))
                .andExpect(jsonPath("$[*].nombre", hasItem("Toby")));
    }

    @Test
    void busquedaPublicaConCombinacionDeFiltrosFunciona() throws Exception {
        mockMvc.perform(get("/api/mascotas")
                        .param("especie", "Perro")
                        .param("ubicacion", "Providencia")
                        .param("genero", "Macho")
                        .param("edad", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Toby"));
    }

    @Test
    void parametrosVaciosONulosNoRompenLaBusquedaNiFiltranIncorrectamente() throws Exception {
        mockMvc.perform(get("/api/mascotas")
                        .param("especie", "Perro")
                        .param("ubicacion", "")
                        .param("genero", "")
                        .param("edad", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/mascotas")
                        .param("especie", "")
                        .param("ubicacion", "Providencia")
                        .param("genero", "Todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/mascotas")
                        .param("especie", "   ")
                        .param("ubicacion", "Providencia")
                        .param("genero", " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void operacionesPrivadasDeMascotasRequierenToken() throws Exception {
        mockMvc.perform(post("/api/mascotas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Kira",
                                  "especie": "Perro",
                                  "raza": "Border Collie",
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
    void operacionesPrivadasDeMascotasFuncionanConTokenValido() throws Exception {
        String createResponse = mockMvc.perform(post("/api/mascotas")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Kira",
                                  "especie": "Perro",
                                  "raza": "Border Collie",
                                  "edad": 2,
                                  "genero": "Hembra",
                                  "ubicacion": "Nunoa",
                                  "estadoAdopcion": "DISPONIBLE",
                                  "fotoUrl": "https://img/kira"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Kira"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = extractId(createResponse);

        mockMvc.perform(put("/api/mascotas/{id}", id)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Kira",
                                  "especie": "Perro",
                                  "raza": "Border Collie",
                                  "edad": 3,
                                  "genero": "Hembra",
                                  "ubicacion": "Providencia",
                                  "estadoAdopcion": "DISPONIBLE",
                                  "fotoUrl": "https://img/kira2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.edad").value(3))
                .andExpect(jsonPath("$.ubicacion").value("Providencia"));

        mockMvc.perform(delete("/api/mascotas/{id}", id)
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void actualizarYEliminarMascotaInexistenteDevuelven404() throws Exception {
        mockMvc.perform(put("/api/mascotas/999999")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Fantasma",
                                  "especie": "Perro",
                                  "raza": "Mestizo",
                                  "edad": 1,
                                  "genero": "Macho",
                                  "ubicacion": "Santiago",
                                  "estadoAdopcion": "DISPONIBLE",
                                  "fotoUrl": "https://img/fantasma"
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/mascotas/999999")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    private Long extractId(String response) throws Exception {
        Map<String, Object> payload = objectMapper.readValue(response, new TypeReference<>() {});
        return Long.valueOf(payload.get("id").toString());
    }
}
