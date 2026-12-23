package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.gender;
import com.healthmanagement.hospitalmanagement.Enum.bloodgroup;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatientProfileUpdateRequest {

    @NotBlank
    @Size(max = 30)
    private String patientcode;

    @NotBlank
    @Size(max = 50)
    private String firstname;

    @NotBlank
    @Size(max = 50)
    private String lastname;

    @NotBlank
    @Pattern(regexp = "^(0|[1-9][0-9]?|1[01][0-9]|120)$")
    private String age;

    @NotNull
    private gender gender;

    @NotNull
    @Min(6000000000L)
    @Max(9999999999L)
    private Long mobile;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotNull
    private bloodgroup bloodgroup;

    @NotBlank
    @Size(max = 255)
    private String address;

    @NotBlank
    @Pattern(regexp = "^[6-9][0-9]{9}$")
    private String emergencycontact;

    @NotBlank
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$")
    private String admitdate;
}