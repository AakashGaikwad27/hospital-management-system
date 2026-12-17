package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.Enum.role;
import com.healthmanagement.hospitalmanagement.Enum.userstatus;
import com.healthmanagement.hospitalmanagement.dto.ChangePasswordRequest;
import com.healthmanagement.hospitalmanagement.dto.StaffRegisterRequest;
import com.healthmanagement.hospitalmanagement.dto.UserProfileUpdateRequest;
import com.healthmanagement.hospitalmanagement.dto.UserResponse;
import com.healthmanagement.hospitalmanagement.dto.UserStatisticsResponse;
import com.healthmanagement.hospitalmanagement.dto.UserStatusUpdateRequest;
import com.healthmanagement.hospitalmanagement.dto.EmailVerificationStatusResponse;
import com.healthmanagement.hospitalmanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<API_Response<UserResponse>> getCurrentUser() {

        return buildResponse(
                HttpStatus.OK,
                "Current user fetched successfully",
                userService.getCurrentUser()
        );
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<List<UserResponse>>> getAllUsers() {

        return buildResponse(
                HttpStatus.OK,
                "Users fetched successfully",
                userService.getAllUsers()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserResponse>> getUserById(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "User fetched successfully",
                userService.getUserById(id)
        );
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<List<UserResponse>>> getUsersByRole(
            @PathVariable role role) {

        return buildResponse(
                HttpStatus.OK,
                "Users fetched by role successfully",
                userService.getUsersByRole(role)
        );
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<List<UserResponse>>> getUsersByStatus(
            @PathVariable userstatus status) {

        return buildResponse(
                HttpStatus.OK,
                "Users fetched by status successfully",
                userService.getUsersByStatus(status)
        );
    }

    @GetMapping("/pending-verification")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<List<UserResponse>>> getPendingVerificationUsers() {

        return buildResponse(
                HttpStatus.OK,
                "Pending verification users fetched successfully",
                userService.getPendingVerificationUsers()
        );
    }

    @GetMapping("/{id}/verification-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<EmailVerificationStatusResponse>> getVerificationStatus(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "Verification status fetched successfully",
                userService.getVerificationStatus(id)
        );
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserResponse>> activateUser(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "User account activated successfully",
                userService.activateUser(id)
        );
    }

    @PostMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserResponse>> registerStaff(
            @Valid @RequestBody StaffRegisterRequest request) {

        return buildResponse(
                HttpStatus.CREATED,
                "Staff account created successfully. Verification required",
                userService.registerStaff(request)
        );
    }

    @PutMapping("/me/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<API_Response<UserResponse>> updateCurrentUserProfile(
            @Valid @RequestBody UserProfileUpdateRequest request) {

        return buildResponse(
                HttpStatus.OK,
                "Profile updated successfully",
                userService.updateCurrentUserProfile(request)
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserResponse>> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateRequest request) {

        return buildResponse(
                HttpStatus.OK,
                "User status updated successfully",
                userService.updateUserStatus(id, request)
        );
    }

    @PatchMapping("/{id}/unlock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserResponse>> unlockUser(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "User account unlocked successfully",
                userService.unlockUser(id)
        );
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserStatisticsResponse>> getUserStatistics() {

        return buildResponse(
                HttpStatus.OK,
                "User statistics fetched successfully",
                userService.getUserStatistics()
        );
    }

    @PutMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<API_Response<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        userService.changePassword(request);

        return buildResponse(
                HttpStatus.OK,
                "Password changed successfully",
                null
        );
    }

    private <T> ResponseEntity<API_Response<T>> buildResponse(
            HttpStatus status,
            String message,
            T data) {

        API_Response<T> response = new API_Response<>(
                status.value(),
                true,
                message,
                LocalDateTime.now(),
                data
        );

        return ResponseEntity.status(status).body(response);
    }
}