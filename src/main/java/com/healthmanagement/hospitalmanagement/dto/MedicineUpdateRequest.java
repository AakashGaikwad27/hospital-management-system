package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record MedicineUpdateRequest(@NotNull @Valid MedicineRequest medicine, @NotNull Boolean active, @NotNull @PositiveOrZero Long version) {}
