package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponse {

    private Long id;

    private String doctorcode;

    private String firstname;

    private String lastname;

    private gender gender;

    private String email;

    private String mobile;

    private String specialization;

    private String qualification;

    private Integer experience;

    private String registrationnumber;

    private BigDecimal consultationfee;

    private String address;

    private LocalDate joiningdate;

    private boolean available;

    private doctorstatus doctorstatus;

    private Long departmentId;

    private String departmentName;

    private Long userId;

    private boolean accountLinked;
}