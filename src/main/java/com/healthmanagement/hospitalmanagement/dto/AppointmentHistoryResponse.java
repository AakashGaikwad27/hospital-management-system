package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import java.time.*;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record AppointmentHistoryResponse(Long id, Long actorId, AppointmentAction action, AppointmentStatus oldStatus, AppointmentStatus newStatus, LocalDate oldDate, LocalTime oldStart, LocalTime oldEnd, LocalDate newDate, LocalTime newStart, LocalTime newEnd, String reason, LocalDateTime createdAt) {}
