package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

public record BillingStatisticsResponse(LocalDate fromDate, LocalDate toDate, BigDecimal grossPayments, BigDecimal refunds, BigDecimal netRevenue, BigDecimal outstandingBalance, long invoiceCount) {}
