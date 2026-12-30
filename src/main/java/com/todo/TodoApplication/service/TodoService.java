package com.todo.TodoApplication.service;

import com.todo.TodoApplication.dto.request.CreateTodoRequest;
import com.todo.TodoApplication.dto.request.UpdateTodoRequest;
import com.todo.TodoApplication.dto.request.UpdateTodoStatusRequest;
import com.todo.TodoApplication.dto.response.TodoResponse;
import com.todo.TodoApplication.entity.Todo;
import com.todo.TodoApplication.entity.User;
import com.todo.TodoApplication.enums.TodoStatus;
import com.todo.TodoApplication.exception.ResourceNotFoundException;
import com.todo.TodoApplication.repository.TodoRepository;
import com.todo.TodoApplication.repository.UserRepository;
import com.todo.TodoApplication.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public TodoService(
            TodoRepository todoRepository,
            UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TodoResponse createTodo(
            CreateTodoRequest request,
            CustomUserDetails userDetails) {

        User user = getAuthenticatedUser(userDetails);
        String description = request.description() == null
                ? null
                : request.description().trim();

        Todo todo = new Todo(
                request.title().trim(),
                description,
                TodoStatus.PENDING,
                user
        );

        Todo saved = todoRepository.save(todo);
        return TodoResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> getAllTodos(CustomUserDetails userDetails) {
        return todoRepository.findAllByUserIdOrderByCreatedAtDesc(userDetails.getId())
                .stream()
                .map(TodoResponse::from)
                .toList();
    }

    @Transactional
    public TodoResponse updateTodo(
            Long id,
            UpdateTodoRequest request,
            CustomUserDetails userDetails) {

        Todo todo = getOwnedTodo(id, userDetails);
        todo.setTitle(request.title().trim());
        todo.setDescription(request.description() == null ? null : request.description().trim());

        Todo updated = todoRepository.save(todo);
        return TodoResponse.from(updated);
    }

    @Transactional
    public void deleteTodo(Long id, CustomUserDetails userDetails) {
        Todo todo = getOwnedTodo(id, userDetails);
        todoRepository.delete(todo);
    }

    @Transactional
    public TodoResponse updateTodoStatus(
            Long id,
            UpdateTodoStatusRequest request,
            CustomUserDetails userDetails) {

        Todo todo = getOwnedTodo(id, userDetails);
        todo.setStatus(request.status());

        Todo updated = todoRepository.save(todo);
        return TodoResponse.from(updated);
    }

    private Todo getOwnedTodo(Long todoId, CustomUserDetails userDetails) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found"));

        if (!todo.getUser().getId().equals(userDetails.getId())) {
            throw new AccessDeniedException("You do not have permission to access this todo");
        }

        return todo;
    }

    private User getAuthenticatedUser(CustomUserDetails userDetails) {
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found"));
    }
}
