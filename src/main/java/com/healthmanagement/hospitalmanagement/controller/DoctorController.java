package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.Enum.doctorstatus;
import com.healthmanagement.hospitalmanagement.dto.DoctorRequest;
import com.healthmanagement.hospitalmanagement.dto.DoctorResponse;
import com.healthmanagement.hospitalmanagement.service.DoctorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService service;

    @PostMapping("/add")
    public ResponseEntity<API_Response<DoctorResponse>> add(
            @Valid @RequestBody DoctorRequest request) {

        return buildResponse(
                HttpStatus.CREATED,
                "Doctor registered successfully",
                service.add(request)
        );
    }

    @GetMapping("/all")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getall() {

        return buildResponse(
                HttpStatus.OK,
                "Doctors fetched successfully",
                service.getall()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<API_Response<DoctorResponse>> getid(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "Doctor fetched successfully",
                service.getid(id)
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<API_Response<DoctorResponse>> update(
            @Valid @RequestBody DoctorRequest request,
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "Doctor updated successfully",
                service.update(request, id)
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<API_Response<Void>> delete(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                service.delete(id),
                null
        );
    }

    @GetMapping("/search")
    public ResponseEntity<API_Response<List<DoctorResponse>>> search(
            @RequestParam
            @NotBlank(message = "Doctor name is required")
            String name) {

        return buildResponse(
                HttpStatus.OK,
                "Doctor search completed successfully",
                service.searchByName(name.trim())
        );
    }

    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getBySpecialization(
            @PathVariable
            @NotBlank(message = "Specialization is required")
            String specialization) {

        return buildResponse(
                HttpStatus.OK,
                "Doctors fetched by specialization",
                service.getBySpecialization(specialization.trim())
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getByStatus(
            @PathVariable doctorstatus status) {

        return buildResponse(
                HttpStatus.OK,
                "Doctors fetched by status",
                service.getByStatus(status)
        );
    }

    @GetMapping("/available")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getAvailableDoctors() {

        return buildResponse(
                HttpStatus.OK,
                "Available doctors fetched successfully",
                service.getAvailableDoctors()
        );
    }

    @GetMapping("/experience")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getByExperience(
            @RequestParam
            @Min(value = 0, message = "Experience cannot be negative")
            @Max(value = 70, message = "Experience cannot exceed 70 years")
            Integer years) {

        return buildResponse(
                HttpStatus.OK,
                "Doctors fetched by experience",
                service.getByExperience(years)
        );
    }

    @GetMapping("/sort/experience")
    public ResponseEntity<API_Response<List<DoctorResponse>>> sortByExperience() {

        return buildResponse(
                HttpStatus.OK,
                "Doctors sorted by experience",
                service.sortByExperience()
        );
    }

    @GetMapping("/sort/fee")
    public ResponseEntity<API_Response<List<DoctorResponse>>> sortByConsultationFee() {

        return buildResponse(
                HttpStatus.OK,
                "Doctors sorted by consultation fee",
                service.sortByFee()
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