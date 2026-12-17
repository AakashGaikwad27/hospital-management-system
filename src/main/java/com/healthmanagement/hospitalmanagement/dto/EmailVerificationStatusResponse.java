package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationStatusResponse {

    private Long userId;
    private String email;
    private role role;
    private userstatus status;
    private boolean emailverified;
    private boolean profileLinked;
    private boolean eligibleForActivation;
    private LocalDateTime verifiedAt;
}