package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record InvoiceCreateRequest(@NotNull @Positive Long appointmentId, @NotNull @Size(max=50) List<@NotNull @Valid InvoiceItemRequest> items, @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal discountAmount, @NotNull @DecimalMin("0.00") @DecimalMax("100.00") @Digits(integer=3,fraction=2) BigDecimal taxRate) {}
