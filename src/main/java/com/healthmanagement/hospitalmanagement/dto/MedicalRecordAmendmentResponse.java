package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.math.BigDecimal;
import com.healthmanagement.hospitalmanagement.Enum.MedicalRecordAction;
public record MedicalRecordAmendmentResponse(Long id, Long actorId, MedicalRecordAction action, String reason, String previousSnapshot, String newSnapshot, LocalDateTime createdAt) {}
