package com.healthmanagement.hospitalmanagement.dto;

import java.math.BigDecimal;

public record DoctorDirectoryResponse(Long id, String firstname, String lastname, String specialization, String qualification, Integer experience, BigDecimal consultationfee, Long departmentId, String departmentName) {
}
