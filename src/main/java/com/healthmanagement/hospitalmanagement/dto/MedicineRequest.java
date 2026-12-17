package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record MedicineRequest(@NotBlank @Size(max=40) String code, @NotBlank @Size(max=150) String name, @NotBlank @Size(max=150) String genericName, @NotBlank @Size(max=80) String strength, @NotNull MedicineForm form) {}
