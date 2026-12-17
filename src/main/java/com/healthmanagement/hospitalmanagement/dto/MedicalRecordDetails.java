package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
public record MedicalRecordDetails(
    @Size(max=2000) String symptoms,
    @Size(max=2000) String diagnosis,
    @Size(max=1000) String allergies,
    @Size(max=2000) String treatmentPlan,
    @Size(max=4000) String clinicalNotes,
    @Min(1) @Max(400) Integer systolic,
    @Min(1) @Max(300) Integer diastolic,
    @Min(1) @Max(400) Integer heartRate,
    @DecimalMin("20.00") @DecimalMax("50.00") @Digits(integer=3,fraction=2) BigDecimal temperature,
    @Min(0) @Max(100) Integer oxygenSaturation,
    @DecimalMin("1.00") @DecimalMax("300.00") @Digits(integer=4,fraction=2) BigDecimal heightCm,
    @DecimalMin("0.01") @DecimalMax("700.00") @Digits(integer=4,fraction=2) BigDecimal weightKg,
     LocalDate followUpDate
) {}
