package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.Enum.departmentstatus;
import com.healthmanagement.hospitalmanagement.dto.DepartmentRequest;
import com.healthmanagement.hospitalmanagement.dto.DepartmentResponse;
import com.healthmanagement.hospitalmanagement.dto.DepartmentDirectoryResponse;
import com.healthmanagement.hospitalmanagement.dto.DoctorResponse;
import com.healthmanagement.hospitalmanagement.service.DepartmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/department")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DepartmentController {

    private final DepartmentService service;

    @PostMapping("/add")
    public ResponseEntity<API_Response<DepartmentResponse>> add(
            @Valid @RequestBody DepartmentRequest request) {

        return buildResponse(
                HttpStatus.CREATED,
                "Department created successfully",
                service.add(request)
        );
    }

    @GetMapping("/all")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> getall() {

        return buildResponse(
                HttpStatus.OK,
                "Departments retrieved successfully",
                service.getall()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<API_Response<DepartmentResponse>> getid(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "Department retrieved successfully",
                service.getid(id)
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<API_Response<DepartmentResponse>> update(
            @Valid @RequestBody DepartmentRequest request,
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "Department updated successfully",
                service.update(request, id)
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<API_Response<String>> delete(
            @PathVariable Long id) {

        return buildResponse(
                HttpStatus.OK,
                "Department deactivated successfully",
                service.delete(id)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> search(
            @RequestParam @NotBlank String name) {

        return buildResponse(
                HttpStatus.OK,
                "Department search completed successfully",
                service.searchByName(name)
        );
    }

    @GetMapping("/location")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> location(
            @RequestParam @NotBlank String location) {

        return buildResponse(
                HttpStatus.OK,
                "Departments retrieved by location",
                service.searchByLocation(location)
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> status(
            @PathVariable departmentstatus status) {

        return buildResponse(
                HttpStatus.OK,
                "Departments retrieved by status",
                service.getByStatus(status)
        );
    }

    @GetMapping("/active")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> active() {

        return buildResponse(
                HttpStatus.OK,
                "Active departments retrieved successfully",
                service.getActiveDepartments()
        );
    }

    @GetMapping("/sort/name")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> sortByName() {

        return buildResponse(
                HttpStatus.OK,
                "Departments sorted successfully",
                service.sortByName()
        );
    }

    @GetMapping("/statistics")
    public ResponseEntity<API_Response<Map<String, Long>>> statistics() {

        return buildResponse(
                HttpStatus.OK,
                "Department statistics retrieved successfully",
                service.getStatistics()
        );
    }

    @PutMapping("/{departmentId}/assign-doctor/{doctorId}")
    public ResponseEntity<API_Response<DoctorResponse>> assignDoctor(
            @PathVariable Long departmentId,
            @PathVariable Long doctorId) {

        return buildResponse(
                HttpStatus.OK,
                "Doctor assigned to department successfully",
                service.assignDoctor(departmentId, doctorId)
        );
    }

    @GetMapping("/{departmentId}/doctors")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getDepartmentDoctors(
            @PathVariable Long departmentId) {

        return buildResponse(
                HttpStatus.OK,
                "Department doctors retrieved successfully",
                service.getDepartmentDoctors(departmentId)
        );
    }

    @GetMapping("/unassigned-doctors")
    public ResponseEntity<API_Response<List<DoctorResponse>>> getUnassignedDoctors() {

        return buildResponse(
                HttpStatus.OK,
                "Unassigned doctors retrieved successfully",
                service.getUnassignedDoctors()
        );
    }

    @GetMapping("/{departmentId}/statistics")
    public ResponseEntity<API_Response<Map<String, Long>>> getDepartmentStatistics(
            @PathVariable Long departmentId) {

        return buildResponse(
                HttpStatus.OK,
                "Department statistics retrieved successfully",
                service.getDepartmentStatistics(departmentId)
        );
    }

    @PutMapping("/{departmentId}/head/{doctorId}")
    public ResponseEntity<API_Response<DepartmentResponse>> assignHead(
            @PathVariable Long departmentId,
            @PathVariable Long doctorId) {

        return buildResponse(
                HttpStatus.OK,
                "Department head assigned successfully",
                service.assignHead(departmentId, doctorId)
        );
    }

    @GetMapping("/{departmentId}/head")
    public ResponseEntity<API_Response<DoctorResponse>> getHead(
            @PathVariable Long departmentId) {

        return buildResponse(
                HttpStatus.OK,
                "Department head retrieved successfully",
                service.getHead(departmentId)
        );
    }

    @DeleteMapping("/{departmentId}/head")
    public ResponseEntity<API_Response<DepartmentResponse>> removeHead(
            @PathVariable Long departmentId) {

        return buildResponse(
                HttpStatus.OK,
                "Department head removed successfully",
                service.removeHead(departmentId)
        );
    }

    @GetMapping("/without-head")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> withoutHead() {

        return buildResponse(
                HttpStatus.OK,
                "Departments without head retrieved successfully",
                service.getDepartmentsWithoutHead()
        );
    }

    @GetMapping("/with-head")
    public ResponseEntity<API_Response<List<DepartmentResponse>>> withHead() {

        return buildResponse(
                HttpStatus.OK,
                "Departments with head retrieved successfully",
                service.getDepartmentsWithHead()
        );
    }

    @GetMapping("/directory")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public ResponseEntity<API_Response<List<DepartmentDirectoryResponse>>> getDirectory() {
        return buildResponse(HttpStatus.OK, "Department directory fetched successfully", service.getDirectory());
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