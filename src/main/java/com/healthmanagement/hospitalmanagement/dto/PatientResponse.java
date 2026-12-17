package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.bloodgroup;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import com.healthmanagement.hospitalmanagement.Enum.patientstatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponse {

    private Long id;
    private String patientcode;
    private String firstname;
    private String lastname;
    private String age;
    private gender gender;
    private String email;
    private Long mobile;
    private bloodgroup bloodgroup;
    private String address;
    private String emergencycontact;
    private String admitdate;
    private patientstatus status;
    private Long userId;
    private boolean accountLinked;
}