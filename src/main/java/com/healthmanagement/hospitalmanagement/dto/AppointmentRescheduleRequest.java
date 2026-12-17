package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record AppointmentRescheduleRequest(@NotNull LocalDate appointmentDate, @NotNull LocalTime startTime, @NotBlank @Size(max=500) String reason) {}
