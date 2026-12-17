package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record AppointmentResponse(Long id, String reference, Long doctorId, Long patientId, LocalDate appointmentDate, LocalTime startTime, LocalTime endTime, AppointmentStatus status, BigDecimal consultationFee, String reason, LocalDateTime createdAt, LocalDateTime updatedAt) {}
