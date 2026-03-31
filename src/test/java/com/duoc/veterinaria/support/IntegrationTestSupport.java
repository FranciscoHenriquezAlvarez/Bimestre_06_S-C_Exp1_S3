package com.duoc.veterinaria.support;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.duoc.veterinaria.repository.CitaRepository;
import com.duoc.veterinaria.repository.MascotaRepository;
import com.duoc.veterinaria.repository.PacienteRepository;
import com.duoc.veterinaria.repository.UsuarioRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UsuarioRepository usuarioRepository;

    @Autowired
    protected PacienteRepository pacienteRepository;

    @Autowired
    protected CitaRepository citaRepository;

    @Autowired
    protected MascotaRepository mascotaRepository;

    protected String loginAndGetToken(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Map<String, Object> payload = objectMapper.readValue(response, new TypeReference<>() {});
        return payload.get("token").toString();
    }

    protected String bearerToken(String username, String password) throws Exception {
        return "Bearer " + loginAndGetToken(username, password);
    }
}
