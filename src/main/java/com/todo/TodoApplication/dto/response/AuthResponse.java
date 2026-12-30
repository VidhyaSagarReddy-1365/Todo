package com.todo.TodoApplication.dto.response;

public record AuthResponse(
    String message,
    Long id,
    String name,
    String email
) {}
