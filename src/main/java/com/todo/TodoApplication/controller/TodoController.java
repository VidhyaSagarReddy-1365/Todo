package com.todo.TodoApplication.controller;

import com.todo.TodoApplication.dto.request.CreateTodoRequest;
import com.todo.TodoApplication.dto.request.UpdateTodoRequest;
import com.todo.TodoApplication.dto.request.UpdateTodoStatusRequest;
import com.todo.TodoApplication.dto.response.TodoResponse;
import com.todo.TodoApplication.security.CustomUserDetails;
import com.todo.TodoApplication.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody CreateTodoRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        TodoResponse response = todoService.createTodo(request, userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(todoService.getAllTodos(userDetails));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTodoRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(todoService.updateTodo(id, request, userDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        todoService.deleteTodo(id, userDetails);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TodoResponse> updateTodoStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTodoStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return ResponseEntity.ok(todoService.updateTodoStatus(id, request, userDetails));
    }
}
