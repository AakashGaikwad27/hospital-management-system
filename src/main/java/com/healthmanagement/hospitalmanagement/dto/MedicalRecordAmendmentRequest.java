package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
public record MedicalRecordAmendmentRequest(@NotBlank @Size(max=500) String reason, @NotNull @Valid MedicalRecordDetails details, @NotNull @PositiveOrZero Long version) {}
