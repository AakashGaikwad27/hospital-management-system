package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record PaymentRequest(@NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount, @NotNull PaymentMethod method, @Size(max=100) String externalReference, @NotBlank @Size(max=80) String idempotencyKey, @NotNull @PositiveOrZero Long version) {}
