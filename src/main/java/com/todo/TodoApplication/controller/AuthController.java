package com.todo.TodoApplication.controller;

import com.todo.TodoApplication.dto.request.LoginRequest;
import com.todo.TodoApplication.dto.request.SignupRequest;
import com.todo.TodoApplication.dto.response.ApiResponse;
import com.todo.TodoApplication.dto.response.AuthResponse;
import com.todo.TodoApplication.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> signup(
            @Valid @RequestBody SignupRequest request) {

        ApiResponse response = authService.signup(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthService.LoginResult result = authService.login(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.cookie().toString())
                .body(result.body());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout() {
        var clearedCookie = authService.logout();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearedCookie.toString())
                .body(new ApiResponse("Logout successful"));
    }
}
