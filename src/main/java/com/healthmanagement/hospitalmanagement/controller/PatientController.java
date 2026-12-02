package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.PatientRequest;
import com.healthmanagement.hospitalmanagement.dto.PatientResponse;
import com.healthmanagement.hospitalmanagement.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService service;

    @PostMapping("/add")
    public ResponseEntity<API_Response<PatientResponse>> add(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse patient = service.add(request);

        return buildResponse(
                HttpStatus.CREATED,
                "Patient added successfully",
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