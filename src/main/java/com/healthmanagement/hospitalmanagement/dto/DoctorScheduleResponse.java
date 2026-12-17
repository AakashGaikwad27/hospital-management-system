package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record DoctorScheduleResponse(Long id, Long doctorId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, int consultationMinutes, boolean active, List<ScheduleBreakResponse> breaks) {}
