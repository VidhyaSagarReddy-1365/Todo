package com.todo.TodoApplication.repository;

import com.todo.TodoApplication.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
