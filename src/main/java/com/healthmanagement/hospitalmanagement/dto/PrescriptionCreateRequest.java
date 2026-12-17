package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record PrescriptionCreateRequest(@NotNull @Positive Long medicalRecordId, @Size(max=2000) String instructions, @NotEmpty @Size(max=50) List<@NotNull @Valid PrescriptionItemRequest> items) {}
