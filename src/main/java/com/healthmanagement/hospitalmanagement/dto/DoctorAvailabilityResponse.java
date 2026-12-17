package com.healthmanagement.hospitalmanagement.dto;
import java.time.*;
import java.util.List;
public record DoctorAvailabilityResponse(Long doctorId, LocalDate date, String reason, List<Slot> slots) {
    public record Slot(Long scheduleId, LocalTime startTime, LocalTime endTime) {}
}
