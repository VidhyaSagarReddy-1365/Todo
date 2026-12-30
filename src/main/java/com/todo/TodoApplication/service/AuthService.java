package com.todo.TodoApplication.service;

import com.todo.TodoApplication.dto.request.LoginRequest;
import com.todo.TodoApplication.dto.request.SignupRequest;
import com.todo.TodoApplication.dto.response.ApiResponse;
import com.todo.TodoApplication.dto.response.AuthResponse;
import com.todo.TodoApplication.entity.User;
import com.todo.TodoApplication.exception.UserAlreadyExistsException;
import com.todo.TodoApplication.repository.UserRepository;
import com.todo.TodoApplication.security.CustomUserDetails;
import com.todo.TodoApplication.security.JwtService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public ApiResponse signup(SignupRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must not exceed 72 bytes");
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        User user = new User(
                request.name().trim(),
                email,
                encodedPassword
        );

        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            if (userRepository.existsByEmail(email)) {
                throw new UserAlreadyExistsException("Email already registered");
            }
            throw ex;
        }

        return new ApiResponse("User registered successfully");
    }

    public LoginResult login(LoginRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        ResponseCookie cookie = jwtService.createJwtCookie(token);

        User user = userDetails.getUser();
        AuthResponse body = new AuthResponse(
                "Login successful",
                user.getId(),
                user.getName(),
                user.getEmail()
        );

        return new LoginResult(cookie, body);
    }

    public ResponseCookie logout() {
        SecurityContextHolder.clearContext();
        return jwtService.clearJwtCookie();
    }

    public record LoginResult(ResponseCookie cookie, AuthResponse body) {}
}
