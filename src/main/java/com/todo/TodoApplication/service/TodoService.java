package com.todo.TodoApplication.service;

import com.todo.TodoApplication.dto.request.CreateTodoRequest;
import com.todo.TodoApplication.dto.response.TodoResponse;
import com.todo.TodoApplication.entity.Todo;
import com.todo.TodoApplication.entity.User;
import com.todo.TodoApplication.enums.TodoStatus;
import com.todo.TodoApplication.repository.TodoRepository;
import com.todo.TodoApplication.repository.UserRepository;
import com.todo.TodoApplication.security.CustomUserDetails;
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

    private User getAuthenticatedUser(CustomUserDetails userDetails) {
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found"));
    }
}
