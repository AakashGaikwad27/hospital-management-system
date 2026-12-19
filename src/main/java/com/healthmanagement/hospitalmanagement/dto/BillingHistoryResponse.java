package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record BillingHistoryResponse(Long id, Long actorId, BillingAction action, String reason, String previousSnapshot, String newSnapshot, LocalDateTime createdAt) {}
