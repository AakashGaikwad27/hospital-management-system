package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.EmailVerificationRequest;
import com.healthmanagement.hospitalmanagement.dto.EmailVerificationConfirmRequest;
import com.healthmanagement.hospitalmanagement.service.EmailVerificationService;
import com.healthmanagement.hospitalmanagement.service.VerificationRateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth/verification")
@RequiredArgsConstructor
public class EmailVerificationController {

    private final EmailVerificationService verificationService;

    private final VerificationRateLimitService rateLimitService;

    @PostMapping("/request")
    public ResponseEntity<API_Response<Void>> requestVerification(
            @Valid @RequestBody EmailVerificationRequest request,
            HttpServletRequest httpRequest) {

        if (!rateLimitService.allowRequest(
                httpRequest.getRemoteAddr())) {

            return buildResponse(
                    HttpStatus.TOO_MANY_REQUESTS,
                    false,
                    "Too many verification requests. Please try again later"
            );
        }

        verificationService.requestVerification(request.getEmail());

        return buildResponse(
                HttpStatus.OK,
                true,
                "If the account is eligible, a verification email will be sent"
        );
    }

    @PostMapping("/confirm")
    public ResponseEntity<API_Response<Void>> confirmVerification(
            @Valid @RequestBody EmailVerificationConfirmRequest request,
            HttpServletRequest httpRequest) {

        if (!rateLimitService.allowRequest(
                httpRequest.getRemoteAddr())) {

            return buildResponse(
                    HttpStatus.TOO_MANY_REQUESTS,
                    false,
                    "Too many verification requests. Please try again later"
            );
        }

        verificationService.confirmVerification(request.getToken());

        return buildResponse(
                HttpStatus.OK,
                true,
                "Email verified successfully. Administrator activation is required"
        );
    }

    private ResponseEntity<API_Response<Void>> buildResponse(
            HttpStatus status,
            boolean success,
            String message) {

        API_Response<Void> response = new API_Response<>(
                status.value(),
                success,
                message,
                LocalDateTime.now(),
                null
        );

        return ResponseEntity.status(status).body(response);
    }
}