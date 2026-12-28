package com.fiapx.core.user.adapter.in.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiapx.core.support.IntegrationTest;
import com.fiapx.core.user.adapter.out.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerIT extends IntegrationTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    UserRepository users;

    @BeforeEach
    void clean() {
        users.deleteAll();
    }

    @Test
    @DisplayName("Deve retornar o perfil do usuário autenticado")
    void shouldReturnOwnProfileWhenAuthenticated() throws Exception {
        String token = registerAndLogin();

        mvc.perform(get("/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("Deve retornar 401 sem token ou com token inválido")
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        mvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/users/me").header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve retornar 404 quando o usuário do token não existir mais")
    void shouldReturn404WhenUserNoLongerExists() throws Exception {
        String token = registerAndLogin();
        users.deleteAll();

        mvc.perform(get("/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    private String registerAndLogin() throws Exception {
        send("/auth/register", Map.of("name", "Ana", "email", "ana@example.com", "password", "senha-forte"));
        String body = send("/auth/login", Map.of("email", "ana@example.com", "password", "senha-forte"));
        return json.readTree(body).get("token").asText();
    }

    private String send(String path, Map<String, String> payload) throws Exception {
        return mvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(payload)))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
    }
}
