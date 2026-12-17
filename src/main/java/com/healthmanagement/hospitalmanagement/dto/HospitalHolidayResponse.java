package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record HospitalHolidayResponse(Long id, LocalDate holidayDate, String name, boolean active) {}
