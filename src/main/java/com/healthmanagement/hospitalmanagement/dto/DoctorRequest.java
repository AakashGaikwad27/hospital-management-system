package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.Enum.gender;
import jakarta.validation.constraints.*;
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
public class DoctorRequest {

    @NotBlank(message = "Doctor code is required")
    @Size(max = 30, message = "Doctor code cannot exceed 30 characters")
    private String doctorcode;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    private String firstname;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    private String lastname;

    @NotNull(message = "Gender is required")
    private gender gender;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$",
            message = "Invalid mobile number")
    private String mobile;

    @NotBlank(message = "Specialization is required")
    @Size(max = 100, message = "Specialization cannot exceed 100 characters")
    private String specialization;

    @NotBlank(message = "Qualification is required")
    @Size(max = 150, message = "Qualification cannot exceed 150 characters")
    private String qualification;

    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    @Max(value = 70, message = "Experience cannot exceed 70 years")
    private Integer experience;

    @NotBlank(message = "Medical registration number is required")
    @Size(max = 50, message = "Registration number cannot exceed 50 characters")
    private String registrationnumber;

    @NotNull(message = "Consultation fee is required")
    @DecimalMin(value = "0.00", message = "Consultation fee cannot be negative")
    @Digits(integer = 8, fraction = 2,
            message = "Invalid consultation fee format")
    private BigDecimal consultationfee;

    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningdate;

    @NotNull(message = "Availability is required")
    private Boolean available;

    @NotNull(message = "Doctor status is required")
    private doctorstatus doctorstatus;
}