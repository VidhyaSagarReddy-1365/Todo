package com.todo.TodoApplication.controller;

import com.todo.TodoApplication.repository.TodoRepository;
import com.todo.TodoApplication.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoDeleteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private UserRepository userRepository;

    private Cookie aliceCookie;
    private Cookie bobCookie;
    private Long aliceTodoId;

    @BeforeEach
    void setUp() throws Exception {
        todoRepository.deleteAll();
        userRepository.deleteAll();

        aliceCookie = registerAndLogin("Alice", "alice@example.com");
        bobCookie = registerAndLogin("Bob", "bob@example.com");

        MvcResult createResult = mockMvc.perform(post("/api/todos")
                        .cookie(aliceCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Todo to delete"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        aliceTodoId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").asLong();
    }

    @Test
    void deleteTodoSucceedsForOwnerWithNoContent() throws Exception {
        mockMvc.perform(delete("/api/todos/{id}", aliceTodoId)
                        .cookie(aliceCookie))
                .andExpect(status().isNoContent());

        assertThat(todoRepository.findById(aliceTodoId)).isEmpty();
    }

    @Test
    void deleteTodoByDifferentUserReturnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/todos/{id}", aliceTodoId)
                        .cookie(bobCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have permission to access this todo"));

        assertThat(todoRepository.findById(aliceTodoId)).isPresent();
    }

    @Test
    void deleteNonExistentTodoReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/todos/{id}", 99999L)
                        .cookie(aliceCookie))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Todo not found"));
    }

    @Test
    void deleteTodoWithoutCookieReturnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/todos/{id}", aliceTodoId))
                .andExpect(status().isUnauthorized());
    }

    private Cookie registerAndLogin(String name, String email) throws Exception {
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "email": "%s",
                                  "password": "password123"
                                }
                                """.formatted(name, email)))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "password123"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();

        return loginResult.getResponse().getCookie("access_token");
    }
}
