package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record MedicineResponse(Long id, String code, String name, String genericName, String strength, MedicineForm form, boolean active, long version) {}
