package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record ScheduleBreakRequest(@NotNull LocalTime startTime, @NotNull LocalTime endTime, @Size(max=255) String reason) {}
