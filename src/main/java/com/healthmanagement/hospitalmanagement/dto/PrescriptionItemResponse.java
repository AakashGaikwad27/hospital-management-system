package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
public record PrescriptionItemResponse(Long id, Long medicineId, String medicineName, String genericName, String strength, MedicineForm form, String dosage, String frequency, String route, int durationDays, String instructions) {}
