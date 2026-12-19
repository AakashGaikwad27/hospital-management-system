package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record PaymentResponse(Long id, String reference, Long invoiceId, PaymentMethod method, PaymentStatus status, BigDecimal amount, BigDecimal refundedAmount, String externalReference, LocalDateTime createdAt, long version) {}
