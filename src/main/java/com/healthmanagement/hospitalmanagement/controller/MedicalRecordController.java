package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.service.MedicalRecordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/medical-records")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
public class MedicalRecordController {
    private final MedicalRecordService service;
    public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages) {}
    private <T> PageResponse<T> page(Page<T> p) { return new PageResponse<>(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages()); }
    private <T> ResponseEntity<API_Response<T>> result(HttpStatus status,T data) {
        return ResponseEntity.status(status).body(new API_Response<>(status.value(),true,"Success",LocalDateTime.now(),data));
    }
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> create(@Valid @RequestBody MedicalRecordCreateRequest request) { return result(HttpStatus.CREATED,service.create(request)); }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> update(@PathVariable Long id,@Valid @RequestBody MedicalRecordUpdateRequest request) { return result(HttpStatus.OK,service.update(id,request)); }
    @PatchMapping("/{id}/finalize")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> finalizeRecord(@PathVariable Long id,@RequestParam @PositiveOrZero Long version) { return result(HttpStatus.OK,service.finalizeRecord(id,version)); }
    @PostMapping("/{id}/amendments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> amend(@PathVariable Long id,@Valid @RequestBody MedicalRecordAmendmentRequest request) { return result(HttpStatus.OK,service.amend(id,request)); }
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) { return result(HttpStatus.OK,service.get(id)); }
    @GetMapping
    public ResponseEntity<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return result(HttpStatus.OK,page(service.list(page,size))); }
    @GetMapping("/{id}/amendments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> history(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return result(HttpStatus.OK,page(service.history(id,page,size))); }
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ResponseEntity<?> statistics() { return result(HttpStatus.OK,service.statistics()); }
}
