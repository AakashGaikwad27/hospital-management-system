package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record InvoiceItemRequest(@NotBlank @Size(max=200) String description, @Min(1) @Max(10000) int quantity, @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal unitPrice) {}
