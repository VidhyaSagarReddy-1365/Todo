package com.todo.TodoApplication.service;

import com.todo.TodoApplication.entity.User;
import com.todo.TodoApplication.repository.UserRepository;
import com.todo.TodoApplication.dto.request.SignupRequest;
import com.todo.TodoApplication.dto.response.ApiResponse;
import com.todo.TodoApplication.exception.UserAlreadyExistsException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ApiResponse signup(SignupRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(
                    "Email already registered");
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 bytes");
        }

        String encodedPassword =
                passwordEncoder.encode(request.password());

        User user = new User(
                request.name().trim(),
                email,
                encodedPassword
        );

        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            if (userRepository.existsByEmail(email)) {
                throw new UserAlreadyExistsException(
                        "Email already registered");
            }
            throw ex;
        }

        return new ApiResponse("User registered successfully");
    }
}