package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record DoctorLeaveRequest(@NotNull LocalDate startDate, @NotNull LocalDate endDate, @Size(max=255) String reason) {}
