package com.fiapx.core.auth.adapter.in.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiapx.core.support.IntegrationTest;
import com.fiapx.core.user.adapter.out.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIT extends IntegrationTest {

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
    @DisplayName("Deve cadastrar o usuário sem expor a senha e gravá-la como hash")
    void shouldRegisterUserWhenPayloadIsValid() throws Exception {
        register("Ana", "Ana@Example.com", "senha-forte").andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        assertThat(users.findByEmail("ana@example.com").orElseThrow().getPassword())
                .isNotEqualTo("senha-forte");
    }

    @Test
    @DisplayName("Deve retornar 409 quando o e-mail já estiver cadastrado")
    void shouldReturn409WhenEmailIsAlreadyInUse() throws Exception {
        register("Ana", "ana@example.com", "senha-forte").andExpect(status().isCreated());

        register("Outra", "ANA@example.com", "senha-forte").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Deve retornar 400 com os campos inválidos")
    void shouldReturn400WhenPayloadIsInvalid() throws Exception {
        register("", "nao-e-email", "123").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("Deve retornar o token quando as credenciais forem válidas")
    void shouldReturnTokenWhenCredentialsAreValid() throws Exception {
        register("Ana", "ana@example.com", "senha-forte");

        login("ana@example.com", "senha-forte").andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.expires_in").value(900));
    }

    @Test
    @DisplayName("Deve retornar 401 para senha errada ou usuário inexistente")
    void shouldReturn401WhenCredentialsAreInvalid() throws Exception {
        register("Ana", "ana@example.com", "senha-forte");

        login("ana@example.com", "errada").andExpect(status().isUnauthorized());
        login("ninguem@example.com", "senha-forte").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve renovar pelo cookie HttpOnly uma única vez e encerrar no logout")
    void shouldRotateRefreshCookieWhenRefreshing() throws Exception {
        register("Ana", "ana@example.com", "senha-forte");
        Cookie first = login("ana@example.com", "senha-forte").andReturn().getResponse().getCookie("refresh_token");
        assertThat(first.isHttpOnly()).isTrue();
        assertThat(first.getPath()).isEqualTo("/api/auth");

        Cookie second = mvc.perform(post("/auth/refresh").cookie(first))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getCookie("refresh_token");

        mvc.perform(post("/auth/logout").cookie(second)).andExpect(status().isNoContent());
        mvc.perform(post("/auth/refresh").cookie(second)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").cookie(first)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh")).andExpect(status().isUnauthorized());
    }

    private ResultActions register(String name, String email, String password) throws Exception {
        return send("/auth/register", Map.of("name", name, "email", email, "password", password));
    }

    private ResultActions login(String email, String password) throws Exception {
        return send("/auth/login", Map.of("email", email, "password", password));
    }

    private ResultActions send(String path, Map<String, String> payload) throws Exception {
        return mvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(payload)));
    }
}
