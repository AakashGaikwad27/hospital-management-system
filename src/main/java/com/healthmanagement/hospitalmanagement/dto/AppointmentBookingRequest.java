package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record AppointmentBookingRequest(@Positive Long patientId, @NotNull @Positive Long doctorId, @NotNull LocalDate appointmentDate, @NotNull LocalTime startTime, @Size(max=500) String reason) {}
