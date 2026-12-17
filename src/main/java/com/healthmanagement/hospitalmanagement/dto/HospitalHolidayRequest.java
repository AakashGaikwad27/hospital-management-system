package com.healthmanagement.hospitalmanagement.dto;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;

public record HospitalHolidayRequest(@NotNull LocalDate holidayDate, @NotBlank @Size(max=150) String name) {}
