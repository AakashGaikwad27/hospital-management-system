package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.bloodgroup;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import com.healthmanagement.hospitalmanagement.Enum.patientstatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PatientRequest {

    @NotBlank(message = "Patient code is required")
    @Size(max = 30, message = "Patient code cannot exceed 30 characters")
    private String patientcode;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    private String firstname;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    private String lastname;

    @NotBlank(message = "Age is required")
    @Pattern(regexp = "^(0|[1-9][0-9]?|1[01][0-9]|120)$",
            message = "Age must be between 0 and 120")
    private String age;

    @NotNull(message = "Gender is required")
    private gender gender;

    @NotNull(message = "Mobile number is required")
    @Min(value = 6000000000L, message = "Invalid mobile number")
    @Max(value = 9999999999L, message = "Invalid mobile number")
    private Long mobile;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Blood group is required")
    private bloodgroup bloodgroup;

    @NotNull(message = "Aadhaar number is required")
    @Min(value = 200000000000L, message = "Invalid Aadhaar number")
    @Max(value = 999999999999L, message = "Invalid Aadhaar number")
    private Long aadhar;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @NotBlank(message = "Emergency contact is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$",
            message = "Invalid emergency contact number")
    private String emergencycontact;

    @NotBlank(message = "Admission date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$",
            message = "Admission date must be in YYYY-MM-DD format")
    private String admitdate;

    @NotNull(message = "Patient status is required")
    private patientstatus status;
}