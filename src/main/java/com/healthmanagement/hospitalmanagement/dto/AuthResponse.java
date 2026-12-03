package com.healthmanagement.hospitalmanagement.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accesstoken;

    private String tokentype;

    private Long expiresin;

    private UserResponse user;
}