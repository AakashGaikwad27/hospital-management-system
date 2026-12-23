package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.PatientRequest;
import com.healthmanagement.hospitalmanagement.dto.PatientResponse;
import com.healthmanagement.hospitalmanagement.dto.UserResponse;
import com.healthmanagement.hospitalmanagement.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.healthmanagement.hospitalmanagement.dto.PatientStatusRequest;
import java.time.LocalDateTime;
import java.util.List;
import com.healthmanagement.hospitalmanagement.dto.PatientProfileUpdateRequest;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PatientController {

    private final PatientService service;

    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<API_Response<PatientResponse>> add(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse patient = service.add(request);

        return buildResponse(
                HttpStatus.CREATED,
                "Patient added successfully",
                patient
        );
    }
    @PutMapping("/{id}/profile")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<PatientResponse>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody PatientProfileUpdateRequest request) {

        PatientResponse patient = service.updateProfile(id, request);

        return buildResponse(
                HttpStatus.OK,
                "Patient profile updated successfully",
                patient
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<PatientResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PatientStatusRequest request) {

        PatientResponse patient = service.updateStatus(id, request);

        return buildResponse(
                HttpStatus.OK,
                "Patient status updated successfully",
                patient
        );
    }

    @GetMapping("/all")
    public ResponseEntity<API_Response<List<PatientResponse>>> getall() {

        List<PatientResponse> patients = service.getall();

        return buildResponse(
                HttpStatus.OK,
                "Patients fetched successfully",
                patients
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<API_Response<PatientResponse>> getid(
            @PathVariable Long id) {

        PatientResponse patient = service.getid(id);

        return buildResponse(
                HttpStatus.OK,
                "Patient fetched successfully",
                patient
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<API_Response<PatientResponse>> update(
            @Valid @RequestBody PatientRequest request,
            @PathVariable Long id) {

        PatientResponse patient = service.update(request, id);

        return buildResponse(
                HttpStatus.OK,
                "Patient updated successfully",
                patient
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<API_Response<Void>> delete(
            @PathVariable Long id) {

        service.delete(id);

        return buildResponse(
                HttpStatus.OK,
                "Patient deleted successfully",
                null
        );
    }

    @PatchMapping("/{patientId}/link-user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<PatientResponse>> linkUserAccount(
            @PathVariable Long patientId,
            @PathVariable Long userId) {

        PatientResponse patient =
                service.linkUserAccount(patientId, userId);

        return buildResponse(
                HttpStatus.OK,
                "Patient user account linked successfully",
                patient
        );
    }

    @GetMapping("/{patientId}/account")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<API_Response<UserResponse>> getPatientAccount(
            @PathVariable Long patientId) {

        UserResponse user = service.getPatientAccount(patientId);

        return buildResponse(
                HttpStatus.OK,
                "Patient account fetched successfully",
                user
        );
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<API_Response<PatientResponse>> getCurrentPatient() {

        PatientResponse patient = service.getCurrentPatient();

        return buildResponse(
                HttpStatus.OK,
                "Patient profile fetched successfully",
                patient
        );
    }

    private <T> ResponseEntity<API_Response<T>> buildResponse(
            HttpStatus status, String message, T data) {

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