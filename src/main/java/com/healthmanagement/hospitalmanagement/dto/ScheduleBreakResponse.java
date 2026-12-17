package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record ScheduleBreakResponse(Long id, Long scheduleId, LocalTime startTime, LocalTime endTime, String reason) {}
