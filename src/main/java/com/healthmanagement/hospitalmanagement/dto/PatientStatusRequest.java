package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.patientstatus;
import jakarta.validation.constraints.NotNull;

public record PatientStatusRequest(
        @NotNull(message = "Patient status is required")
        patientstatus status
) {
}