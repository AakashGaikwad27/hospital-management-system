package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String firstname;

    private String lastname;

    private String email;

    private String mobile;

    private role role;

    private userstatus status;

    private boolean emailverified;

    private LocalDateTime lastlogin;

    private LocalDateTime createdat;
}