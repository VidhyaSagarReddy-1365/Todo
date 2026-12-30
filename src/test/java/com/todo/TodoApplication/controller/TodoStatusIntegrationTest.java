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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoStatusIntegrationTest {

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
                                  "title": "Finish backend",
                                  "description": "Implement status endpoint"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        aliceTodoId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").asLong();
    }

    @Test
    void updateStatusSucceedsForOwner() throws Exception {
        mockMvc.perform(patch("/api/todos/{id}/status", aliceTodoId)
                        .cookie(aliceCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(aliceTodoId))
                .andExpect(jsonPath("$.title").value("Finish backend"))
                .andExpect(jsonPath("$.description").value("Implement status endpoint"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/todos/{id}/status", aliceTodoId)
                        .cookie(aliceCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "COMPLETED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void updateStatusRejectsNullOrInvalidStatusWithBadRequest() throws Exception {
        mockMvc.perform(patch("/api/todos/{id}/status", aliceTodoId)
                        .cookie(aliceCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("Status is required"));

        mockMvc.perform(patch("/api/todos/{id}/status", aliceTodoId)
                        .cookie(aliceCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "INVALID_STATUS"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateStatusByDifferentUserReturnsForbidden() throws Exception {
        mockMvc.perform(patch("/api/todos/{id}/status", aliceTodoId)
                        .cookie(bobCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "COMPLETED"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have permission to access this todo"));
    }

    @Test
    void updateStatusForNonExistentTodoReturnsNotFound() throws Exception {
        mockMvc.perform(patch("/api/todos/{id}/status", 99999L)
                        .cookie(aliceCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "COMPLETED"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Todo not found"));
    }

    @Test
    void updateStatusWithoutCookieReturnsUnauthorized() throws Exception {
        mockMvc.perform(patch("/api/todos/{id}/status", aliceTodoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "COMPLETED"
                                }
                                """))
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
