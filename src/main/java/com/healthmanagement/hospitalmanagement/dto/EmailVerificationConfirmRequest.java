package com.healthmanagement.hospitalmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationConfirmRequest {

    @NotBlank(message = "Verification token is required")
    @Pattern(
            regexp = "^[A-Za-z0-9_-]{43}$",
            message = "Invalid verification token format"
    )
    private String token;
}