package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.math.BigDecimal;
import com.healthmanagement.hospitalmanagement.Enum.MedicalRecordStatus;
public record MedicalRecordResponse(Long id, String reference, Long appointmentId, Long doctorId, Long patientId, MedicalRecordStatus status, MedicalRecordDetails details, BigDecimal bmi, LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime finalizedAt, long version) {}
