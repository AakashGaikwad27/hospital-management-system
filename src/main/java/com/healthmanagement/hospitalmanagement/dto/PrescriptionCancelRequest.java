package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record PrescriptionCancelRequest(@NotBlank @Size(max=500) String reason, @NotNull @PositiveOrZero Long version) {}
