package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record RefundResponse(Long id, String reference, Long paymentId, BigDecimal amount, RefundStatus status, String reason, String externalReference, LocalDateTime createdAt) {}
