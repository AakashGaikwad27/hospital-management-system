package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record PrescriptionResponse(Long id, String reference, Long medicalRecordId, Long doctorId, Long patientId, PrescriptionStatus status, String instructions, List<PrescriptionItemResponse> items, LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime issuedAt, LocalDateTime cancelledAt, String cancellationReason, long version) {}
