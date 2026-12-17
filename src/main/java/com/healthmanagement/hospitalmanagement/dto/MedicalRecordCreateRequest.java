package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
public record MedicalRecordCreateRequest(@NotNull @Positive Long appointmentId, @NotNull @Valid MedicalRecordDetails details) {}
