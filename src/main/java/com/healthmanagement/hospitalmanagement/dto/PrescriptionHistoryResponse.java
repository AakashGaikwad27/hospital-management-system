package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record PrescriptionHistoryResponse(Long id, Long actorId, PrescriptionAction action, String reason, String previousSnapshot, String newSnapshot, LocalDateTime createdAt) {}
