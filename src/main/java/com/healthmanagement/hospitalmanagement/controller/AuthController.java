package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.AuthResponse;
import com.healthmanagement.hospitalmanagement.dto.LoginRequest;
import com.healthmanagement.hospitalmanagement.dto.RegisterRequest;
import com.healthmanagement.hospitalmanagement.dto.UserResponse;
import com.healthmanagement.hospitalmanagement.service.AuthService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import com.healthmanagement.hospitalmanagement.service.LoginRateLimitService;
import com.healthmanagement.hospitalmanagement.Exception.ErrorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LoginRateLimitService loginRateLimitService;

    @PostMapping("/register")
    public ResponseEntity<API_Response<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse user = authService.register(request);

        return buildResponse(
                HttpStatus.CREATED,
                "Registration successful. Account verification required",
                user
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {

        if (!loginRateLimitService.allowRequest(servletRequest.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", "60")
                    .body(new ErrorResponse(429, "Too many login requests", LocalDateTime.now()));
        }

        AuthResponse authResponse = authService.login(request);

        return buildResponse(
                HttpStatus.OK,
                "Login successful",
                authResponse
        );
    }

    private <T> ResponseEntity<API_Response<T>> buildResponse(
            HttpStatus status,
            String message,
            T data) {

        API_Response<T> response = new API_Response<>(
                status.value(),
                true,
                message,
                LocalDateTime.now(),
                data
        );

        return ResponseEntity.status(status).body(response);
    }
}