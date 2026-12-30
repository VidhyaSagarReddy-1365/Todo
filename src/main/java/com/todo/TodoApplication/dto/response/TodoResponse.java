package com.todo.TodoApplication.dto.response;

import com.todo.TodoApplication.entity.Todo;
import com.todo.TodoApplication.enums.TodoStatus;

import java.time.Instant;

public record TodoResponse(
    Long id,
    String title,
    String description,
    TodoStatus status,
    Instant createdAt,
    Instant updatedAt
) {
    public static TodoResponse from(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.getStatus(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}
