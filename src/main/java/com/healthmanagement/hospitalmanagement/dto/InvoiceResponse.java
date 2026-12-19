package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record InvoiceResponse(Long id, String reference, Long appointmentId, Long patientId, InvoiceStatus status, BigDecimal subtotal, BigDecimal discountAmount, BigDecimal taxRate, BigDecimal taxAmount, BigDecimal totalAmount, BigDecimal paidAmount, BigDecimal refundedAmount, BigDecimal balanceAmount, String currency, List<InvoiceItemResponse> items, LocalDateTime issuedAt, LocalDateTime cancelledAt, String cancellationReason, LocalDateTime createdAt, LocalDateTime updatedAt, long version) {}
