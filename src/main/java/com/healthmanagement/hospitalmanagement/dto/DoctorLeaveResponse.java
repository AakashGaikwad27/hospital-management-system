package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record DoctorLeaveResponse(Long id, Long doctorId, LocalDate startDate, LocalDate endDate, String reason, boolean active) {}
