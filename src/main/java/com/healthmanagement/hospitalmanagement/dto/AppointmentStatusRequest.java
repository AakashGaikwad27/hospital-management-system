package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record AppointmentStatusRequest(@NotNull AppointmentStatus status, @Size(max=500) String reason) {}
