package com.todo.TodoApplication.dto.request;

import com.todo.TodoApplication.enums.TodoStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTodoStatusRequest(

    @NotNull(message = "Status is required")
    TodoStatus status

) {}
