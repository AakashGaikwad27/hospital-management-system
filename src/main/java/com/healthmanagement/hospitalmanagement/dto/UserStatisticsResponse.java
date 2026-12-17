package com.healthmanagement.hospitalmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserStatisticsResponse {

    private long totalusers;

    private long totaladmins;
    private long totaldoctors;
    private long totalpatients;
    private long totalreceptionists;

    private long activeusers;
    private long inactiveusers;
    private long suspendedusers;
    private long lockedusers;
    private long pendingverificationusers;

    private long verifiedusers;
    private long unverifiedusers;
}