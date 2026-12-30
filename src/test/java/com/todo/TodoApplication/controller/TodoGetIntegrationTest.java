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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoGetIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private UserRepository userRepository;

    private Cookie aliceCookie;
    private Cookie bobCookie;

    @BeforeEach
    void setUp() throws Exception {
        todoRepository.deleteAll();
        userRepository.deleteAll();

        aliceCookie = registerAndLogin("Alice", "alice@example.com");
        bobCookie = registerAndLogin("Bob", "bob@example.com");
    }

    @Test
    void getAllTodosReturnsOnlyAuthenticatedUsersTodos() throws Exception {
        createTodo(aliceCookie, "Alice task 1");
        createTodo(aliceCookie, "Alice task 2");
        createTodo(bobCookie, "Bob task");

        mockMvc.perform(get("/api/todos").cookie(aliceCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].title").value(org.hamcrest.Matchers.containsInAnyOrder(
                        "Alice task 1",
                        "Alice task 2"
                )));
    }

    @Test
    void getAllTodosReturnsEmptyArrayWhenNoneExist() throws Exception {
        mockMvc.perform(get("/api/todos").cookie(bobCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getAllTodosWithoutCookieReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/todos"))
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

    private void createTodo(Cookie cookie, String title) throws Exception {
        mockMvc.perform(post("/api/todos")
                        .cookie(cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s"
                                }
                                """.formatted(title)))
                .andExpect(status().isCreated());
    }
}
