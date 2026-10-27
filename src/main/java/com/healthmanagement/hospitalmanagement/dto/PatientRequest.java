package com.healthmanagement.hospitalmanagement.dto;


import com.healthmanagement.hospitalmanagement.Enum.bloodgroup;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import com.healthmanagement.hospitalmanagement.Enum.patientstatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor

public class PatientRequest {

    @NotBlank(message = "required")
    private String patientcode;
    @NotBlank(message = "Name is Required")
    private String firstname;
    @NotBlank(message = "Required")
    private String lastname;
    @NotNull(message = "age is required")
    private String age;
    @NotNull(message = "gender is required")
    private gender gender;
    @NotNull(message = "mobile is required")
    private Long mobile;
//    @Pattern(regexp = "[6-9]\\d{9}$",message = "invalid phone number")
//    private Long mobile;
    @Email(message = "invalid email format")
    private String email;
    @NotNull(message = "required")
    private bloodgroup bloodgroup;
    @NotNull(message = "required")
    private Long aadhar;
    @NotNull(message = "REquired")
    private String address;
    @NotBlank(message = "Required")
    private String emergencycontact;
    @NotNull(message = "Required")
    private String admitdate;
    @NotNull(message = "status is Required")
    private patientstatus status;


}
