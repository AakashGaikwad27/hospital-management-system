package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.departmentstatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponse {

    private Long id;

    private String departmentcode;

    private String departmentname;

    private String description;

    private String location;

    private String contactnumber;

    private String email;

    private LocalDate establisheddate;

    private departmentstatus status;

    private Long headDoctorId;

    private String headDoctorCode;

    private String headDoctorName;
}