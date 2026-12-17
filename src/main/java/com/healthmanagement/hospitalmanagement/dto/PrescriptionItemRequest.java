package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record PrescriptionItemRequest(@NotNull @Positive Long medicineId, @NotBlank @Size(max=100) String dosage, @NotBlank @Size(max=100) String frequency, @NotBlank @Size(max=80) String route, @Min(1) @Max(3650) int durationDays, @Size(max=500) String instructions) {}
